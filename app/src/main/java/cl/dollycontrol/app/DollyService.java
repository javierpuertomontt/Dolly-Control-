package cl.dollycontrol.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.Locale;

public class DollyService extends AccessibilityService {
    private static final String CAMERA="com.android.camera";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private LinearLayout overlay, body;
    private ScrollView settingsScroll;
    private TextView status, range, fromLabel, toLabel, durationLabel, gainLabel;
    private SeekBar fromBar,toBar,durationBar,gainBar,delayBar;
    private Button profileButton, curveButton, modeButton, actionButton, toggleButton;
    private CheckBox verified;
    private SharedPreferences prefs;
    private boolean visible, expanded=true, tele, automatic, armed, running, waiting, recording, cameraActive, lastRecording, busy;
    private int curve=1, runId, lastOrientation;
    private int duration=5, delay=0;
    private float from=1f,to=2f,gain=1f;
    private GestureDescription.StrokeDescription leftStroke,rightStroke;
    private float cx,cy,lastSpan,beginSpan,endSpan;
    
    private int step;
    private float touchX,touchY;
    private int oldX,oldY;
    private static final int ACCENT=0xffe8bd65, PANEL=0xff171b21;
    private final Runnable watcher=new Runnable(){@Override public void run(){refreshCamera();handler.postDelayed(this,400);}};
    @Override protected void onServiceConnected(){
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        prefs=getSharedPreferences("dolly",MODE_PRIVATE);
        tele=prefs.getBoolean("tele",false); automatic=prefs.getBoolean("automatic",false);
        curve=prefs.getInt("curve",1); duration=prefs.getInt("duration",5);delay=prefs.getInt("delay",0);
        loadProfile(); lastOrientation=getResources().getConfiguration().orientation;
        handler.removeCallbacks(watcher); handler.post(watcher);
    }
    private void loadProfile(){
        String key=tele?"tele":"main";
        from=clamp(prefs.getFloat(key+"from",minZoom()));
        to=clamp(prefs.getFloat(key+"to",tele?5f:2f));
        gain=Math.max(.5f,Math.min(1.5f,prefs.getFloat(key+"gain",1f)));
    }
    private void save(){
        String k=tele?"tele":"main";
        prefs.edit().putBoolean("tele",tele).putBoolean("automatic",automatic).putInt("curve",curve)
                .putInt("duration",duration).putInt("delay",delay).putFloat(k+"from",from)
                .putFloat(k+"to",to).putFloat(k+"gain",gain).apply();
    }
    private float minZoom(){return tele?2.6f:1f;}
    private float maxZoom(){return tele?15f:2.5f;}
    private float clamp(float f){return Math.max(minZoom(),Math.min(maxZoom(),f));}
    private int dp(float d){return Math.round(d*getResources().getDisplayMetrics().density);}
    private String fmt(float f){return String.format(Locale.US,"%.1f×",f);}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        if(e==null) return;
        if(e.getPackageName()!=null&&CAMERA.contentEquals(e.getPackageName())) handler.post(this::refreshCamera);
        else if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||e.getEventType()==AccessibilityEvent.TYPE_WINDOWS_CHANGED) handler.post(this::refreshCamera);
    }
    private boolean nativeCameraInFront(){
        try{
            for(AccessibilityWindowInfo w:getWindows()){
                if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION) continue;
                if(!w.isActive()&&!w.isFocused()) continue;
                AccessibilityNodeInfo n=w.getRoot();
                if(n!=null){boolean same=CAMERA.contentEquals(n.getPackageName());n.recycle();if(same)return true;}
            }
            AccessibilityNodeInfo a=getRootInActiveWindow(); if(a==null)return false;
            boolean ok=CAMERA.contentEquals(a.getPackageName());a.recycle();return ok;
        }catch(Exception e){return false;}
    }
    private boolean recordingExposed(){
        AccessibilityNodeInfo root=null;
        try{
            root=getRootInActiveWindow();
            if(root==null||!CAMERA.contentEquals(root.getPackageName()))return false;
            return hasStopRecording(root,0);
        }catch(Exception e){return false;} finally{if(root!=null)root.recycle();}
    }
    private boolean hasStopRecording(AccessibilityNodeInfo n,int depth){
        if(depth>12)return false;
        String s=(String.valueOf(n.getText())+" "+String.valueOf(n.getContentDescription())).toLowerCase(Locale.ROOT);
        if(s.contains("stop recording")||s.contains("stop video recording")||s.contains("detener grabación")||s.contains("detener la grabación")||s.contains("finalizar grabación")||s.contains("fin de grabación")||s.contains("dejar de grabar"))return true;
        for(int i=0;i<n.getChildCount();i++){
            AccessibilityNodeInfo c=n.getChild(i);
            if(c!=null){boolean found=hasStopRecording(c,depth+1);c.recycle();if(found)return true;}
        }return false;
    }
    private void refreshCamera(){
        if(wm==null)return;
        boolean now=nativeCameraInFront();
        int orient=getResources().getConfiguration().orientation;
        if(orient!=lastOrientation){
            lastOrientation=orient; abort("Rotación: confirma de nuevo"); if(verified!=null)verified.setChecked(false);
            if(visible){hide();if(now)show();}
        }
        cameraActive=now;
        if(!now){ if(visible){abort("Cámara cerrada");hide();} lastRecording=false;recording=false;return; }
        if(!visible)show();
        if(!visible)return;
        recording=recordingExposed();
        if(armed&&recording&&!lastRecording){armed=false;beginCountdown();}
        lastRecording=recording;
    }
    private TextView label(String s,int size){
        TextView t=new TextView(this); t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);return t;
    }
    private Button button(String s){
        Button b=new Button(this);b.setText(s); b.setTextSize(12);b.setAllCaps(false);b.setMinHeight(dp(36)); b.setMinimumHeight(dp(36));b.setPadding(dp(6),0,dp(6),0);return b;
    }
    private LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);return r;}
    private void addEqual(LinearLayout r,Button b){r.addView(b,new LinearLayout.LayoutParams(0,dp(42),1));}
    private void show(){
        if(visible||wm==null)return;
        overlay=new LinearLayout(this);overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setPadding(dp(8),dp(4),dp(8),dp(6));
        GradientDrawable shape=new GradientDrawable();shape.setCornerRadius(dp(14));shape.setColor(PANEL);shape.setStroke(dp(1),0xff565b63);overlay.setBackground(shape);
        lp=new WindowManager.LayoutParams(dp(280),WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=dp(8);lp.y=dp(45);
        LinearLayout header=row();
        TextView title=label("Dolly Control  ⋮",15);title.setTextColor(ACCENT);
        header.addView(title,new LinearLayout.LayoutParams(0,dp(38),1));
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN){touchX=e.getRawX();touchY=e.getRawY();oldX=lp.x;oldY=lp.y;return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE){DisplayMetrics dm=metrics();lp.x=Math.max(0,Math.min(dm.widthPixels-overlay.getWidth(),oldX+(int)(e.getRawX()-touchX)));lp.y=Math.max(0,Math.min(dm.heightPixels-overlay.getHeight(),oldY+(int)(e.getRawY()-touchY)));try{wm.updateViewLayout(overlay,lp);}catch(Exception ignored){}return true;}return true;
        });
        toggleButton=button("−");header.addView(toggleButton,new LinearLayout.LayoutParams(dp(44),dp(38)));overlay.addView(header);
        status=label("Selecciona la lente nativa antes de grabar",12);overlay.addView(status);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);settingsScroll=new ScrollView(this);settingsScroll.setFillViewport(false);settingsScroll.addView(body);int maxHeight=Math.max(dp(100),metrics().heightPixels-dp(165));overlay.addView(settingsScroll,new LinearLayout.LayoutParams(-1,Math.min(dp(550),maxHeight)));
        profileButton=button("");body.addView(profileButton);
        range=label("",12);body.addView(range);
        fromLabel=label("",13);body.addView(fromLabel);fromBar=bar(body,0,v->{from=minZoom()+v/10f;if(verified!=null)verified.setChecked(false);updateLabels();save();});
        toLabel=label("",13);body.addView(toLabel);toBar=bar(body,0,v->{to=minZoom()+v/10f;updateLabels();save();});
        Button swap=button("Invertir inicio / final");body.addView(swap);swap.setOnClickListener(v->{if(running||waiting||armed)return;float f=from;from=to;to=f;verified.setChecked(false);syncBars();save();});
        durationLabel=label("",13);body.addView(durationLabel);durationBar=bar(body,59,v->{duration=v+1;updateLabels();save();});durationBar.setProgress(duration-1);
        TextView dl=label("Cuenta regresiva: "+delay+" s",13);body.addView(dl);delayBar=bar(body,10,v->{delay=v;dl.setText("Cuenta regresiva: "+delay+" s");save();});delayBar.setProgress(delay);
        curveButton=button(""); modeButton=button("");
        LinearLayout controls=row();addEqual(controls,curveButton);addEqual(controls,modeButton);body.addView(controls);
        gainLabel=label("",13);body.addView(gainLabel);gainBar=bar(body,100,v->{gain=.5f+v/100f;updateLabels();save();});
        verified=new CheckBox(this);verified.setText("Confirmo lente y zoom inicial en Cámara");verified.setTextColor(Color.WHITE);verified.setTextSize(12);body.addView(verified);
        profileButton.setOnClickListener(v->{if(running||waiting||armed)return;save();tele=!tele;loadProfile();verified.setChecked(false);syncBars();save();});
        curveButton.setOnClickListener(v->{if(!running&&!waiting&&!armed){curve=(curve+1)%4;updateLabels();save();}});
        modeButton.setOnClickListener(v->{if(!running&&!waiting&&!armed){automatic=!automatic;updateLabels();save();}});
        actionButton=button("INICIAR ZOOM");actionButton.setTextColor(ACCENT);overlay.addView(actionButton);actionButton.setOnClickListener(v->action());
        toggleButton.setOnClickListener(v->{expanded=!expanded;settingsScroll.setVisibility(expanded?android.view.View.VISIBLE:android.view.View.GONE);toggleButton.setText(expanded?"−":"+");});
        syncBars();
        settingsScroll.setVisibility(expanded?android.view.View.VISIBLE:android.view.View.GONE);toggleButton.setText(expanded?"−":"+");
        try{wm.addView(overlay,lp);visible=true;}catch(Exception e){visible=false;}
    }
    private interface Change{void value(int v);}
    private SeekBar bar(LinearLayout parent,int max,Change change){
        SeekBar s=new SeekBar(this);s.setMax(max);parent.addView(s,new LinearLayout.LayoutParams(-1,dp(34)));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int v,boolean user){if(user&&!running&&!waiting&&!armed)change.value(v);}
            public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}
        });return s;
    }
    private void syncBars(){
        int m=Math.round((maxZoom()-minZoom())*10);fromBar.setMax(m);toBar.setMax(m);fromBar.setProgress(Math.round((from-minZoom())*10));toBar.setProgress(Math.round((to-minZoom())*10));gainBar.setProgress(Math.round((gain-.5f)*100));updateLabels();
    }
    private void updateLabels(){
        if(profileButton==null||curveButton==null||modeButton==null||gainLabel==null)return;
        profileButton.setText(tele?"Teleobjetivo · 2,6×":"Principal · 1×");
        range.setText("Rango solicitado: "+fmt(minZoom())+" – "+fmt(maxZoom())+" (experimental)");
        fromLabel.setText("Zoom inicial confirmado: "+fmt(from));toLabel.setText("Zoom final solicitado: "+fmt(to));
        durationLabel.setText("Duración: "+duration+" s");
        gainLabel.setText(String.format(Locale.US,"Calibración: %.2f",gain));
        curveButton.setText(new String[]{"Lineal","Suave","Acelera","Frena"}[curve]);
        modeButton.setText(automatic?"Automático":"Manual");
    }
    private void say(String s){if(status!=null)status.setText(s);}
    private void hide(){if(visible){try{wm.removeView(overlay);}catch(Exception ignored){}}visible=false;overlay=null;}
    private void action(){
        if(running||waiting||armed){abort("Cancelado");return;}
        if(busy){say("Esperando que Android termine el gesto");return;}
        if(!nativeCameraInFront()){say("Abre Cámara primero");return;}
        if(verified==null||!verified.isChecked()){say("Confirma la lente y el zoom inicial");expanded=true;settingsScroll.setVisibility(android.view.View.VISIBLE);toggleButton.setText("−");return;}
        if(Math.abs(from-to)<.05f){say("Elige dos aumentos distintos");return;}
        save();expanded=false;settingsScroll.setVisibility(android.view.View.GONE);toggleButton.setText("+");
        if(automatic&&!recordingExposed()){armed=true;actionButton.setText("CANCELAR");say("Armado: esperando señal nativa de grabación");return;}
        beginCountdown();
    }
    private void beginCountdown(){
        if(!nativeCameraInFront()){abort("Cámara no activa");return;}
        armed=false; waiting=true; actionButton.setText("CANCELAR");int id=++runId;
        countdown(id,delay);
    }
    private void countdown(int id,int n){
        if(id!=runId||!waiting)return;
        if(!nativeCameraInFront()){abort("Cámara cerrada");return;}
        if(n==0){waiting=false;startGesture(id);return;}
        say("Comienza en "+n+" s");handler.postDelayed(()->countdown(id,n-1),1000);
    }
    private DisplayMetrics metrics(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d;}
    private void startGesture(int id){
        if(!nativeCameraInFront()){abort("Cámara cerrada");return;}
        DisplayMetrics m=metrics();
        cx=m.widthPixels*.5f;cy=m.heightPixels*.50f;
        float totalRatio=(float)Math.pow(to/from,gain);
        if(totalRatio>6f||totalRatio<1f/6f){abort("Rango demasiado amplio: reduce calibración o zoom");return;}
        float maxSpan=.62f*Math.min(m.widthPixels,m.heightPixels);
        beginSpan=totalRatio>1?maxSpan/totalRatio:maxSpan;
        endSpan=beginSpan*totalRatio;
        // Position the compact overlay above the gesture rather than covering the two touch targets.
        lp.x=dp(8);lp.y=dp(42);try{wm.updateViewLayout(overlay,lp);}catch(Exception ignored){}
        lastSpan=beginSpan;leftStroke=null;rightStroke=null;step=0;running=true;busy=false;
        actionButton.setText("DETENER"); say("Zoom experimental "+fmt(from)+" → "+fmt(to));advance(id);
    }
    private float ease(float t){
        switch(curve){case 1:return t*t*(3f-2f*t);case 2:return t*t;case 3:return 1f-(1f-t)*(1f-t);default:return t;}
    }
    private Path path(float x1,float x2){Path p=new Path();p.moveTo(x1,cy);p.lineTo(x2,cy);return p;}
    private void advance(int id){
        if(id!=runId||!running)return;
        if(!nativeCameraInFront()){abort("Cámara cerrada");return;}
        int parts=Math.max(1,duration*8);
        float next=Math.min(1f,(++step)/(float)parts);
        float span=(float)(beginSpan*Math.pow(endSpan/beginSpan,ease(next)));
        boolean cont=step<parts;
        long ms=Math.max(1,Math.round(duration*1000f/parts));
        try{
            Path l=path(cx-lastSpan/2,cx-span/2),r=path(cx+lastSpan/2,cx+span/2);
            leftStroke=leftStroke==null?new GestureDescription.StrokeDescription(l,0,ms,cont):leftStroke.continueStroke(l,0,ms,cont);
            rightStroke=rightStroke==null?new GestureDescription.StrokeDescription(r,0,ms,cont):rightStroke.continueStroke(r,0,ms,cont);
            GestureDescription g=new GestureDescription.Builder().addStroke(leftStroke).addStroke(rightStroke).build();
            lastSpan=span;busy=true;
            boolean accepted=dispatchGesture(g,new GestureResultCallback(){
                @Override public void onCompleted(GestureDescription gd){busy=false;if(id!=runId||!running){release();return;} if(cont){advance(id);}else{running=false;leftStroke=rightStroke=null;say("Finalizado: comprueba el aumento real");actionButton.setText("INICIAR ZOOM");if(verified!=null)verified.setChecked(false);}}
                @Override public void onCancelled(GestureDescription gd){busy=false;leftStroke=rightStroke=null;if(id==runId)abort("Gesto interrumpido");}
            },handler);
            if(!accepted){busy=false;leftStroke=rightStroke=null;abort("Android rechazó el gesto");}
        }catch(Exception e){busy=false;leftStroke=rightStroke=null;abort("No se pudo continuar el gesto");}
    }
    private void release(){
        GestureDescription.StrokeDescription l=leftStroke,r=rightStroke;leftStroke=rightStroke=null;
        if(l==null||r==null||!l.willContinue()||!r.willContinue()||!nativeCameraInFront())return;
        try{dispatchGesture(new GestureDescription.Builder()
            .addStroke(l.continueStroke(path(cx-lastSpan/2,cx-lastSpan/2),0,20,false))
            .addStroke(r.continueStroke(path(cx+lastSpan/2,cx+lastSpan/2),0,20,false)).build(),null,handler);}catch(Exception ignored){}
    }
    private void abort(String message){
        ++runId;running=false;waiting=false;armed=false;if(!busy)release();
        if(actionButton!=null)actionButton.setText("INICIAR ZOOM");
        if(verified!=null)verified.setChecked(false);say(message);
    }
    @Override public void onInterrupt(){abort("Servicio interrumpido");hide();}
    @Override public void onDestroy(){handler.removeCallbacks(watcher);abort("Servicio detenido");hide();super.onDestroy();}
}

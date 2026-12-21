package cl.dollycontrol.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
import android.view.ViewGroup;
import android.graphics.Color;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,48,28,32); root.setBackgroundColor(Color.rgb(19,22,28));
        scroll.addView(root); setContentView(scroll);
        add(root,"Dolly Control",32);
        add(root,"Control flotante experimental · Xiaomi 14T Pro",16);
        add(root,"1. Activa el servicio de accesibilidad de Dolly Control. Android puede requerir permitir ajustes restringidos desde la información de la aplicación.",17);
        Button enable = new Button(this); enable.setText("Abrir Accesibilidad"); enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(enable);
        add(root,"2. Abre Cámara → Vídeo → 4K a 60 FPS. Selecciona 1× para principal o 2,6× para teleobjetivo antes de grabar. Comprueba que la cámara nativa conserve la lente.",17);
        add(root,"3. Pulsa el panel flotante, elige el perfil, indica el zoom actual y objetivo y arma el movimiento. Prueba primero Ruleta · mantener y arrastrar en vertical 4K60. Si no mueve el zoom, prueba Pellizco · un solo gesto. Las curvas avanzadas solo se mantienen en el método segmentado anterior. Ajusta la sensibilidad mediante pruebas cortas.",17);
        add(root,"Importante: la aplicación no puede consultar o bloquear el sensor físico de una cámara ajena. Los perfiles limitan los valores solicitados, no garantizan el zoom real. Detén el movimiento si observas un cambio de lente.",16);
        add(root,"Funciona sin red. Solo envía gestos a com.android.camera cuando está en primer plano. No captura ni guarda imágenes. La activación automática depende de que Xiaomi exponga el estado de grabación a Accesibilidad.",16);
        Button open = new Button(this); open.setText("Abrir cámara de Xiaomi"); open.setOnClickListener(v -> { Intent i=getPackageManager().getLaunchIntentForPackage("com.android.camera"); if(i!=null) startActivity(i); else { try {startActivity(new Intent("android.media.action.VIDEO_CAPTURE"));} catch(Exception e){Toast.makeText(this,"Abre Cámara manualmente",Toast.LENGTH_SHORT).show();} } }); root.addView(open);
    }
    private void add(LinearLayout root,String s,int z){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(Color.WHITE);t.setPadding(0,12,0,12);root.addView(t,new LinearLayout.LayoutParams(-1,-2));}
}

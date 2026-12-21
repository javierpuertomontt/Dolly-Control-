# Dolly Control · v0.1.0 experimental

APK de control de zoom mediante accesibilidad para la cámara original del Xiaomi 14T Pro (Android 16 / HyperOS 3).

- Panel flotante exclusivo de la cámara Xiaomi, movible y plegable.
- Retrato y paisaje, cuenta regresiva, cuatro curvas temporales, duración 1–60 s y calibración por perfil.
- Perfiles independientes: principal (1–2,5×), teleobjetivo (2,6–15×). **Los límites son de los valores solicitados, no un bloqueo físico del sensor.** Los gestos de zoom pueden producir otro resultado según la cámara; verificar la lente original y el aumento en 4K60 antes de usar.
- Inicial indicado por el usuario y destino configurable; conserva los ajustes de cada perfil. Inicio manual o automático si Xiaomi expone el botón de detener grabación mediante accesibilidad.
- La primera versión usa pellizco continuo en vez de la ruleta nativa para no tocar los botones de cambio de lente. La ruleta requiere calibración adicional.
- Sin permiso de Internet y sin captura de pantalla. Accesibilidad solo se emplea para detectar el primer plano de Cámara y enviar gestos en esa aplicación.
- Tras activar el servicio, seleccionar la lente en Cámara y confirmar el aumento inicial antes de iniciar. Si el gesto se desvía o Xiaomi cambia el sensor, detenerlo y recalibrar.

## Compilar

Actions → Compilar Dolly Control → ejecución exitosa → artefacto Dolly-Control-APK. APK experimental firmada para depuración; la clave se conserva mediante caché, no garantiza actualizaciones tras caducar. Ver [protocolo de pruebas](docs/PRUEBAS.md).

No sustituye la cámara nativa ni interfiere con la resolución de vídeo seleccionada.

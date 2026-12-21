# Dolly Control · v0.1.1 experimental

APK de control de zoom mediante accesibilidad para la cámara original del Xiaomi 14T Pro (Android 16 / HyperOS 3).

- Panel flotante exclusivo de la cámara Xiaomi, movible y plegable.
- Retrato y paisaje, cuenta regresiva, cuatro curvas temporales, duración 1–60 s y calibración por perfil.
- Perfiles independientes: principal (1–2,5×), teleobjetivo (2,6–15×). **Los límites son de los valores solicitados, no un bloqueo físico del sensor.** Los gestos de zoom pueden producir otro resultado según la cámara; verificar la lente original y el aumento en 4K60 antes de usar.
- Inicial indicado por el usuario y destino configurable; conserva los ajustes de cada perfil. Inicio manual o automático si Xiaomi expone el botón de detener grabación mediante accesibilidad.
- v0.1.1: método predeterminado de ruleta nativa (pulsación larga y un solo arrastre), ruleta previamente abierta, pellizco único y pellizco segmentado anterior como alternativa. Los métodos continuos son lineales; las curvas avanzadas siguen disponibles en el método segmentado. Coordenadas de ruleta iniciales calibradas sobre la grabación vertical 4K60, aún sin prueba física. En horizontal usar el pellizco único.
- Mensajes separados para pulsación larga y arrastre; Android puede cancelar o ignorar gestos aunque el servicio los haya enviado. El panel se ajusta a su contenido y el botón principal tiene mayor contraste.
- Sin permiso de Internet y sin captura de pantalla. Accesibilidad solo se emplea para detectar el primer plano de Cámara y enviar gestos en esa aplicación.
- Tras activar el servicio, seleccionar la lente en Cámara y confirmar el aumento inicial antes de iniciar. Si el gesto se desvía o Xiaomi cambia el sensor, detenerlo y recalibrar.

## Compilar

Actions → Compilar Dolly Control → ejecución exitosa → artefacto Dolly-Control-APK. APK experimental firmada para depuración; la clave se conserva mediante caché, no garantiza actualizaciones tras caducar. Ver [protocolo de pruebas](docs/PRUEBAS.md).

No sustituye la cámara nativa ni interfiere con la resolución de vídeo seleccionada.

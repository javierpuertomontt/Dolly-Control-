# Pruebas en Xiaomi 14T Pro (Android 16, HyperOS 3)
1. Activar accesibilidad. Verificar que el panel solo aparezca cuando está activa la cámara Xiaomi.
2. En 4K60, elegir 1x y comenzar a grabar. Indicar zoom actual 1x y destino 2x; duración 5 s. Confirmar lente y observar zoom real.
3. Repetir en sentido inverso, y con 2,6x como lente de partida y destino 5x.
4. Calibrar la sensibilidad para cada perfil; el zoom solicitado no es una lectura de sensor.
5. Repetir en horizontal y vertical. Verificar que abandonar Cámara interrumpa la automatización.
6. Probar modo automático solo si el estado de grabación es detectado. Si no hay señal de accesibilidad, usar inicio manual.
7. No usar 4K30 para garantizar un bloqueo físico: se observaron transiciones multilelente en ese modo. Confirmar la restricción de lente con el control nativo 4K60.
8. La APK de prueba se firma con una clave debug cacheada en Actions, no se garantiza persistencia de dicha clave si el caché caduca. Para actualizaciones duraderas configurar una clave privada de lanzamiento.

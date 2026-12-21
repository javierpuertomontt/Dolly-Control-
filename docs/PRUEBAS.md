# Pruebas en Xiaomi 14T Pro (Android 16, HyperOS 3)
1. Activar accesibilidad. Verificar que el panel solo aparezca cuando está activa la cámara Xiaomi.
2. En 4K60, elegir 1x y comenzar a grabar. Indicar zoom actual 1x y destino 2x; duración 5 s. Confirmar lente y observar zoom real.
3. Repetir en sentido inverso, y con 2,6x como lente de partida y destino 5x.
4. Calibrar la sensibilidad para cada perfil; el zoom solicitado no es una lectura de sensor.
5. Repetir en horizontal y vertical. Verificar que abandonar Cámara interrumpa la automatización.
6. Probar modo automático solo si el estado de grabación es detectado. Si no hay señal de accesibilidad, usar inicio manual.
7. No usar 4K30 para garantizar un bloqueo físico: se observaron transiciones multilelente en ese modo. Confirmar la restricción de lente con el control nativo 4K60.
8. La APK de prueba se firma con una clave debug cacheada en Actions, no se garantiza persistencia de dicha clave si el caché caduca. Para actualizaciones duraderas configurar una clave privada de lanzamiento.

## v0.1.1
Caso reportado: en 4K60 vertical, inicio 1×, fin 2,5×, 10 s, cuenta regresiva 3 s; el zoom siguió en 1× y el servicio indicó Gesto interrumpido. Probar primero Ruleta · mantener y arrastrar (1× a 2× en 5 s), luego Pellizco · un solo gesto. Si la ruleta no se abre por pulsación larga, abrirla antes del disparo y seleccionar Ruleta ya abierta (sin cuenta regresiva). No tocar la pantalla durante la transición, ya que interrumpe el gesto. Revisar el mensaje del panel y zoom nativo; solo el teléfono puede validar el bloqueo físico de lente.

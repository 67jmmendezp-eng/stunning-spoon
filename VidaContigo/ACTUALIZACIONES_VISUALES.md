# Actualizaciones visuales y avisos

- Barra inferior flotante con forma de píldora, esquinas redondeadas, sombra y margen respecto al borde inferior.
- Tarjetas con esquinas redondeadas, sombra ligera y bandas de color degradado; medicación y agenda tienen acentos diferenciados.
- Cabecera de inicio con degradado verde y reloj digital en tiempo real (actualización cada segundo).
- Animación de entrada de tarjetas y transiciones entre secciones conservadas.
- Canal nuevo de notificaciones de alta importancia con sonido de notificación del dispositivo y patrón de vibración. Se usa un ID de canal nuevo para que Android aplique la configuración sonora en instalaciones actualizadas.
- Permiso de notificaciones de Android 13+ y acceso a alarmas exactas se gestionan por separado; el usuario puede revisar alarmas exactas desde Ayuda > Ajustes.

## Permisos y privacidad

La aplicación pide notificaciones para poder entregar recordatorios. Las alarmas exactas pueden requerir autorización especial en Android 12 o superior. La vibración se declara en el manifiesto.

No se solicita ubicación ni actividad física todavía: el código actual no implementa compartir ubicación en SOS ni medir pasos/actividad. Pedir esos permisos antes de tener una función concreta sería innecesario. Deben añadirse como permisos opcionales con explicación y consentimiento cuando se incorporen esas funciones.

## Limitación de validación

No se ha podido compilar ni ejecutar el proyecto en este entorno porque no hay Gradle ni el JAR del Gradle Wrapper. Abrir en Android Studio y compilar antes de distribuir.

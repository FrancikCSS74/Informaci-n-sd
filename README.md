# Info SD

App Android en Kotlin y Jetpack Compose para consultar la memoria interna y las tarjetas SD del teléfono.

## Funcionalidad

- Lista los volúmenes detectados mediante `StorageManager`.
- Muestra estado, ruta, capacidad total, espacio usado y espacio libre.
- Guarda mediciones localmente y estima el tiempo hasta quedarse sin espacio.
- Indica cuando todavía no hay datos suficientes para hacer una estimación.
- No requiere permisos especiales ni conecta a la red.

## Limitación importante

Android no expone el desgaste físico, los ciclos de escritura ni la salud de una tarjeta SD. En esta app, «vida útil» significa el tiempo estimado hasta quedarse sin espacio, no la vida física de la tarjeta.

## Cómo funciona la estimación

La app guarda el espacio libre de cada volumen cada vez que se abre o se actualiza. Para calcular una estimación necesita al menos dos mediciones separadas por más de una hora y una disminución del espacio libre. Con esos datos calcula el consumo medio diario y el tiempo restante hasta que se agote el espacio.

## Requisitos

- Android 11 (API 30) o superior.
- JDK 17 para compilar.

## Compilación y pruebas

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

# Info SD

Proyecto Android para consultar el espacio y el estado de la memoria interna y de las tarjetas SD.

## Alcance previsto

- Lectura de volúmenes mediante `StorageManager`.
- Espacio total, libre y utilizado.
- Estimación del tiempo hasta quedarse sin espacio a partir de mediciones guardadas.
- La estimación no mide el desgaste físico de las tarjetas SD, porque Android no expone esa información.

## Requisitos

- Android 10 (API 29) o superior.
- Android Studio con JDK 17.

## Compilación

```bash
./gradlew assembleDebug
```

# Pinchazos

Diario sencillo de insulina para Android: qué insulina, cuánta y a qué hora, y unos informes que se entienden.
Todo en local en el móvil, sin cuentas, sin anuncios y sin permiso de Internet. Gratuita.

- **Guía de inicio** la primera vez: qué es, qué insulinas usas (las habituales se eligen con un toque), cómo se
  registra y dónde ver cómo vas. Se puede saltar y repetir desde Ajustes.
- **Registrar**: elige la insulina, la dosis (− y +, o botones rápidos) y la hora ("Ahora", "Hace 15 min"… o cualquiera).
  Último pinchazo (verde si fue hace menos de 3 h), total de hoy, «Deshacer» y «Corregir o borrar».
- **Informes**: periodo (Hoy / 7 días / 30 días / Todo) y filtro por insulina.
  - Media diaria total y su reparto entre insulina **rápida** y **lenta** (basal), y cuánto sube o baja frente al periodo anterior.
  - **Insulina lenta** de los últimos 14 días: cuántos días se la puso y cuáles se saltó (los de antes del primer registro y el
    de hoy, si aún no, no cuentan como olvidos).
  - Total por día en barras, lo que se pone de media en cada momento del día y gráfico día a día.
  - Historial por días para corregir o borrar, y **compartir un resumen en texto** con el médico.
- **Ajustes**: insulinas (tipo, paso de la pluma, dosis máxima; archivar o borrar), copia de seguridad, CSV, idioma,
  guía y política de privacidad.
- **Datos**: copia de seguridad completa en un archivo JSON (insulinas con su configuración y todos los pinchazos;
  al restaurar solo se añade lo que falta), CSV para Excel, y copia automática de Android (Auto Backup).
- **Idiomas**: español, inglés, catalán, euskera, gallego, francés, alemán, italiano y portugués (el del móvil, o el que se
  elija en Ajustes). Los textos están en `textos/` y un test comprueba que ningún idioma se deja nada sin traducir.

Pinchazos solo anota lo que se escribe: no calcula dosis, no recomienda nada y no incluye la glucosa.

Kotlin + Jetpack Compose (Material 3), Room, DataStore. minSdk 26.

## Compilar

Necesita un JDK 17+ (sirve el que trae el SDK de Android):

```bash
export JAVA_HOME="/c/Program Files/Android/openjdk/jdk-21.0.8"
./gradlew assembleRelease      # APK en app/build/outputs/apk/release/ (firmado con la clave de debug, como las anteriores)
./gradlew testDebugUnitTest    # tests unitarios
```

`local.properties` (no versionado) debe apuntar al SDK: `sdk.dir=C\:/Users/<usuario>/AppData/Local/Android/Sdk`.

## Instalar en el móvil

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

O copiar el `.apk` al móvil, abrirlo y permitir "Instalar apps desconocidas".

## Play Store

La política de privacidad está en `docs/privacidad.html` (y se sirve desde la web de Jon), los textos de la ficha
en `docs/FICHA_PLAY.md` y los pasos para publicar en `docs/PLAY_STORE.md`.

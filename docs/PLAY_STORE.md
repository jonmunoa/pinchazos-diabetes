# Subir Pinchazos a la Play Store

Guía paso a paso. Lo marcado con **(tú)** solo lo puedes hacer tú; lo demás ya está preparado en el código.
Los textos de la ficha y las respuestas de los formularios están en [`FICHA_PLAY.md`](FICHA_PLAY.md).

## 1. Cuenta de desarrollador (tú)

1. Entra en <https://play.google.com/console/signup> con la cuenta de Google con la que quieras publicar.
2. Elige cuenta **personal**. Pago único de **25 $**.
3. Verifica tu identidad (DNI) y el teléfono. Tarda de horas a un par de días.
4. Las cuentas personales creadas después del 13/11/2023 tienen que hacer una **prueba cerrada con al menos 12
   personas apuntadas durante 14 días seguidos** antes de pedir el acceso a producción. Quien se salga antes no
   cuenta, así que conviene apuntar a alguna más. La revisión de la solicitud suele tardar hasta 7 días.

Como la app es gratuita, **no hace falta perfil de pagos** ni crear productos.

## 2. Crear la app (tú)

Play Console → **Crear aplicación**:
- Nombre: Pinchazos: diario de insulina (máx. 30 caracteres).
- Idioma: español (España). Aplicación, **gratuita**. Una app gratuita no puede pasar a ser de pago después.

## 3. Clave de subida (te ayudo)

La Play Store firma la app con su propia clave; tú subes con una **clave de subida**. Se crea una vez:

```bash
keytool -genkeypair -v -keystore pinchazos-subida.jks -alias pinchazos -keyalg RSA -keysize 2048 -validity 10000
```

Guarda el `.jks` y la contraseña **fuera del repo** y con copia (si se pierde, Google la puede resetear, pero tarda).
Luego, en la raíz del proyecto, un `keystore.properties` (ya está en `.gitignore`):

```properties
storeFile=C:/ruta/fuera/del/repo/pinchazos-subida.jks
storePassword=…
keyAlias=pinchazos
keyPassword=…
```

> Ojo: la app de la Play Store irá firmada distinto de la que tienes instalada a mano, así que Android no deja
> instalar una encima de la otra. Para pasar de una a otra sin perder nada:
> **Ajustes → Guardar copia de seguridad**, desinstalar, instalar desde Play y **Ajustes → Restaurar copia de
> seguridad**. El archivo lleva las insulinas (con su tipo, paso y dosis máxima) y todos los pinchazos.

## 4. Generar el paquete

```bash
./gradlew bundleRelease -Pplaystore
```

Sale en `app/build/outputs/bundle/release/app-release.aab`. Con `-Pplaystore` va firmado con la clave de subida; sin
`keystore.properties` se firma con la de debug y Play lo rechaza.

El código de versión es el número de commits: cada subida a Play necesita un commit nuevo. El nombre que ve la gente (1.0, 1.1…) se cambia a mano en `versionName` de `app/build.gradle.kts`.

## 5. Ficha y formularios (tú, con los textos preparados)

Todo en [`FICHA_PLAY.md`](FICHA_PLAY.md): descripción con el aviso médico, seguridad de los datos, declaración de
apps de salud, clasificación de contenido y público objetivo. También hace falta:
- **Política de privacidad**: <https://jonmunoa.netlify.app/pinchazos/privacidad> (copia de `docs/privacidad.html` en la
  carpeta `site/pinchazos` del repo `jonmunoa-web`; el enlace de Ajustes abre esa misma dirección). Tiene que estar
  publicada antes de enviar la ficha.
- Capturas (mínimo 2, de móvil), icono 512×512 y gráfico de cabecera 1024×500.

## 6. Pruebas

1. **Pruebas internas** (tú y quien quieras, al momento): para ver la app instalada desde Play.
2. **Prueba cerrada** con las 12 personas durante 14 días.
3. **Solicitar acceso a producción** y, cuando lo aprueben, **Producción**.

## Dónde poner la política de privacidad

Tiene que ser una página web pública. Ahora mismo la sirve la web personal (`jonmunoa.netlify.app`); si alguna vez
prefieres otro sitio, cambia la dirección en `app/src/main/java/com/jon/pinchazos/ui/Enlaces.kt` y en la ficha de Play.

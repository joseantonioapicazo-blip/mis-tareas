# Couple Missions

App Android de lista de tareas. La app es una **ventana a una página web**:
la lista y su diseño viven en la página, así que los cambios llegan solos,
sin instalar otro APK.

- Página de la app: https://joseantonioapicazo-blip.github.io/couple-missions-descarga/app/
- Página de descarga del APK: https://joseantonioapicazo-blip.github.io/couple-missions-descarga/
- Las tareas se guardan en el teléfono (almacenamiento local de la página).
- Si no hay internet, la app muestra el aviso y un botón **Reintentar**.

## 1. Cambiar la lista o el diseño

No hace falta compilar nada. El archivo de la página está en el repositorio
`couple-missions-descarga`, en `app/index.html`.

1. Edita ese archivo y guárdalo en la rama `main`.
2. GitHub Pages publica el cambio en un minuto.
3. La app muestra la versión nueva la próxima vez que se abre.

## 2. Compilar el APK en tu equipo

Necesitas Java 17 o más nuevo y el SDK de Android.

```bash
./gradlew assembleRelease
```

El archivo queda en `app/build/outputs/apk/release/app-release.apk`.

## 3. Publicar el APK

Cada vez que subas a `main`, GitHub Actions compila el APK (pestaña **Actions**,
sección **Artifacts**).

Para publicar una versión nueva, crea una etiqueta:

```bash
git tag v1.1.0
git push origin v1.1.0
```

GitHub crea un **Release** con el APK dentro. La página de descarga muestra
siempre el Release más reciente.

La app ya no busca actualizaciones por su cuenta: no las necesita, porque el
contenido y el diseño llegan desde la página web.

## 4. Firma del APK (ya está configurada)

Android solo instala una actualización si está firmada con la misma clave que
la versión anterior. La clave está en `release.jks`, alias `tareas`, y la
contraseña en `claves-firma.txt`. No subas esos dos archivos a GitHub.

Los secretos del repositorio son `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS` y `KEY_PASSWORD`. Cada Release se firma con la misma clave, así que
la app se actualiza sin desinstalarla.

Si pierdes la clave, la próxima versión no se podrá instalar encima de la app
actual: hay que desinstalarla antes.

## Estructura

```
app/src/main/java/com/mistareas/app/
  MainActivity.kt    Ventana (WebView) que abre la página web
.github/workflows/compilar.yml  Compila y publica el APK
```

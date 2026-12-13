# Couple Missions

Aplicación de Android sencilla: una lista de tareas.

- Añade tareas, márcalas como hechas y bórralas.
- Las tareas se guardan en el teléfono.
- La app busca versiones nuevas en GitHub y se descarga el APK.

## 1. Pon tus datos de GitHub

En `gradle.properties` están estos dos datos:

```
repoOwner=joseantonioapicazo-blip
repoName=mis-tareas
```

`repoOwner` es tu usuario de GitHub. `repoName` es el nombre del repositorio
donde se publica la app. Si cambias de repositorio, cambia estas dos líneas.

## 2. Compila el APK en tu equipo

Necesitas Java 17 o más nuevo y el SDK de Android.

```bash
./gradlew assembleRelease
```

En GitHub no hace falta el archivo `gradle/wrapper/gradle-wrapper.jar`:
la acción `setup-gradle` usa Gradle 8.7 directamente.

El archivo queda en `app/build/outputs/apk/release/app-release.apk`.
Pásalo al teléfono e instálalo. Android pedirá permiso para instalar apps
de origen desconocido.

Para firmarlo con tu clave en tu equipo, pon primero estas variables:

```bash
export KEYSTORE_PATH="$PWD/release.jks"
export KEYSTORE_PASSWORD="la de claves-firma.txt"
export KEY_ALIAS=tareas
export KEY_PASSWORD="la de claves-firma.txt"
```

## 3. Publica la app en GitHub

Sube el proyecto a un repositorio de GitHub llamado como pusiste en
`repoName`:

```bash
git init
git add .
git commit -m "Primera version"
git branch -M main
git remote add origin https://github.com/joseantonioapicazo-blip/mis-tareas.git
git push -u origin main
```

Cada vez que subas a `main`, GitHub Actions compila el APK. Lo puedes bajar
de la pestaña **Actions** del repositorio, en el apartado **Artifacts**.

## 4. Publica una actualización

Crea una etiqueta (tag) nueva y súbela:

```bash
git tag v1.0.1
git push origin v1.0.1
```

GitHub compila el APK y crea un **Release** con el archivo
`couple-missions-1.0.1.apk` dentro. La app ya instalada lo detecta al abrirse
y muestra el botón **Actualizar**.

También puedes tocar el icono de recarga en la barra de arriba para buscar
actualizaciones cuando quieras.

## 5. Firma del APK (ya está configurada)

Android solo instala una actualización si está firmada con la misma clave que
la versión anterior. Esta clave ya está creada y guardada en este equipo, en
el archivo `release.jks`, con el alias `tareas`. La contraseña está en
`claves-firma.txt`. No subas ninguno de los dos archivos a GitHub.

Los cuatro secretos ya están puestos en el repositorio: `KEYSTORE_BASE64`,
`KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`. Cada Release nuevo se firma
con la misma clave, así que la app se actualiza sin desinstalarla.

Si algún día cambias o pierdes `release.jks`, crea una clave nueva así:

```bash
keytool -genkeypair -v -keystore release.jks -alias tareas \
  -keyalg RSA -keysize 2048 -validity 10000
```

Y vuelve a poner el valor de `KEYSTORE_BASE64`:

```bash
base64 -w 0 release.jks > release.txt
```

Si pierdes la clave, la próxima versión no se podrá instalar encima de la
app actual: hay que desinstalarla antes.

## Estructura

```
app/src/main/java/com/mistareas/app/
  MainActivity.kt    Pantalla de la lista
  Tarea.kt           Modelo y guardado en el teléfono
  Actualizador.kt    Busca la última versión en GitHub
  Descargas.kt       Descarga e instala el APK nuevo
.github/workflows/compilar.yml  Compila y publica el APK
```

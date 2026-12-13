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

## 3. Publica la app en GitHub

El proyecto está en
`https://github.com/joseantonioapicazo-blip/mis-tareas`.

Para subir cambios:

```bash
git add .
git commit -m "Cambio"
git push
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

## 5. Firma del APK (importante para las actualizaciones)

Android solo instala una actualización si está firmada con la misma clave que
la versión anterior. Crea una clave una sola vez:

```bash
keytool -genkeypair -v -keystore release.jks -alias tareas \
  -keyalg RSA -keysize 2048 -validity 10000
```

Después añade estos secretos en GitHub: **Settings > Secrets and variables >
Actions > New repository secret**:

| Nombre | Valor |
| --- | --- |
| `KEYSTORE_BASE64` | La clave `release.jks` en base64 (ver abajo) |
| `KEYSTORE_PASSWORD` | La contraseña que pusiste |
| `KEY_ALIAS` | `tareas` |
| `KEY_PASSWORD` | La contraseña de la clave |

Para pasar la clave a base64:

```bash
base64 -w 0 release.jks > release.txt
```

Si no pones los secretos, el APK se firma con la clave de depuración. Sirve
para probar, pero después no podrás actualizar la app con una clave nueva sin
desinstalarla antes. No subas `release.jks` a GitHub.

## Estructura

```
app/src/main/java/com/mistareas/app/
  MainActivity.kt    Pantalla de la lista
  Tarea.kt           Modelo y guardado en el teléfono
  Actualizador.kt    Busca la última versión en GitHub
  Descargas.kt       Descarga e instala el APK nuevo
.github/workflows/compilar.yml  Compila y publica el APK
```

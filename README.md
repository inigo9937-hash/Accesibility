# Barreras Zero

**Barreras Zero** es un prototipo Android para simular una evaluación preliminar de accesibilidad universal en edificios. Permite ajustar parámetros de distintos espacios, ver resultados orientativos por semáforo, seguir la continuidad de la cadena accesible y generar un informe PDF para compartir.

El catálogo de la aplicación incluye referencias al **CTE DB-SUA**, al **Real Decreto 505/2007**, a **UNE 170001:2023** y a algunos perfiles autonómicos. Estas referencias describen los datos codificados en el prototipo: **no constituyen una interpretación oficial ni una certificación de cumplimiento**.

> **Importante:** las reglas y puntuaciones de esta aplicación son orientativas. Verifica siempre los textos legales vigentes y la normativa aplicable al edificio con un profesional competente. La app no sustituye una inspección, auditoría técnica ni informe oficial.

## Funciones

- **Tres tipologías:** residencial, deportivo y cultural.
- **Parámetros configurables** mediante controles deslizantes y selectores, con resultados «Conforme», «Aviso» o «No conforme».
- **Visualización técnica** que cambia al modificar determinados parámetros.
- **Perfiles normativos:** estatal y perfiles parciales para País Vasco, Navarra, Cantabria, Asturias, Galicia, Andalucía, Cataluña, Madrid y Valencia. No se cubren todas las comunidades autónomas ni todos los supuestos normativos.
- **Cadena de accesibilidad:** representa el estado de los eslabones configurados para cada tipología y permite saltar al elemento relacionado.
- **Índice de 0 a 100:** resumen calculado por la aplicación a partir de los estados de sus parámetros; el algoritmo limita a 49 la puntuación cuando marca como crítica una barrera en ciertos elementos.
- **Proyectos guardados:** permite guardar, cargar y eliminar configuraciones localmente en el dispositivo.
- **Informe PDF:** genera un resumen de las evaluaciones y acciones prioritarias, y abre el selector de Android para compartirlo.
- **Diseño adaptable:** navegación y disposición ajustadas a pantallas compactas y ampliadas.

### Elementos incluidos

El catálogo común contempla rampas, puertas, ascensores e itinerarios. Según la tipología, añade elementos como aseos, cocinas y dormitorios; graderías, vestuarios, piscinas y aparcamientos; o exhibiciones, señalización, espectáculos y mostradores.

## Tecnologías

- Kotlin, Jetpack Compose y Material 3.
- AndroidX ViewModel, StateFlow y Coroutines.
- Room para guardar proyectos en el dispositivo.
- `PdfDocument` de Android y `FileProvider` para compartir informes PDF.
- Gradle Wrapper 9.3.1, Android Gradle Plugin 9.1.1 y Kotlin 2.4.21.

## Requisitos

- Android Studio compatible con Android Gradle Plugin 9.1.1.
- JDK 17 o posterior para ejecutar Gradle (JDK 21 recomendado). El módulo configura compatibilidad de código Java 11.
- Android SDK Platform 36.
- Android 7.0 (API 24) o posterior para instalar la aplicación.

Datos del módulo: `applicationId` `com.aistudio.barreraszero.kmtwpx`, `minSdk` 24, `targetSdk` 36 y versión `1.0`.

## Compilar e instalar

Clona el repositorio y entra en la carpeta:

```bash
git clone https://github.com/inigo9937-hash/Accesibility.git
cd Accesibility
```

### Firma de depuración

La configuración de depuración apunta a `debug.keystore`, que no se distribuye en el repositorio. Si no tienes ese archivo en la raíz, crea uno local para desarrollo:

```bash
keytool -genkeypair -v -keystore debug.keystore -storetype JKS -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

Después compila e instala en un dispositivo conectado o emulador:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

El APK de depuración se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

También puedes abrir la carpeta raíz en Android Studio, sincronizar Gradle y ejecutar la configuración `app`.

### Compilación de lanzamiento

La firma de `release` requiere un keystore propio y las variables de entorno `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD`. No se incluyen claves de publicación en el repositorio. **No reutilices la clave de depuración para publicar la aplicación ni subas claves privadas al control de versiones.**

## Pruebas

Para ejecutar las pruebas locales:

```bash
./gradlew test
```

`AccessibilityEvaluatorTest` comprueba casos básicos del evaluador y del índice. Hay también pruebas de ejemplo del proyecto Android; en particular, `ExampleRobolectricTest` aún espera el nombre `My Application`, mientras que el recurso actual se llama `Barreras Zero`, por lo que conviene actualizar esa prueba antes de exigir que toda la suite pase.

## Estructura

```text
app/src/main/java/com/example/
├── domain/
│   ├── data/       # Catálogo de parámetros y perfiles normativos
│   ├── engine/     # Evaluación, índice y cadena de accesibilidad
│   └── model/      # Tipologías y modelos del dominio
├── data/
│   ├── local/      # Room, entidad y DAO de proyectos guardados
│   └── repository/ # Persistencia y conversión de datos
├── pdf/            # Creación y compartición de informes
└── ui/
    ├── components/ # Controles, diagramas y componentes Compose
    ├── theme/      # Tema visual
    ├── MainScreen.kt
    └── MainViewModel.kt
```

El archivo HTML de referencia se encuentra en `public/assets/aistudio/`. Es un recurso web independiente y **no es el punto de entrada de la aplicación Android**; carga Tailwind desde una CDN.

## Datos, privacidad y configuración

- Los proyectos guardados se almacenan localmente en la base Room `barreras_zero.db`. No se configura sincronización de proyectos con un servidor en el módulo Android actual.
- El informe PDF se crea en la caché de la aplicación y se comparte mediante Android. La aplicación receptora que elija el usuario puede guardar o transmitir el archivo.
- `.env.example` es una plantilla del proyecto. No se necesita una clave Gemini para las funciones implementadas en el módulo Android; no añadas claves reales a Git.
- El archivo `.gitignore` excluye keystores y `.env`; mantenlos fuera del repositorio.

## Licencia

No se encuentra un archivo `LICENSE` en el repositorio. Antes de reutilizar, modificar o redistribuir el código, consulta con la persona titular de los derechos.

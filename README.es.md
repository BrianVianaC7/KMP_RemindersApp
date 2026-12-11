<p align="center">
  <img src="iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png" alt="Logo de Tobix" width="96" />
</p>

# Tobix

[English](README.md) | **Español**

Este proyecto comenzó con el objetivo de aprender Kotlin Multiplatform, utilizando [este curso de Udemy](https://www.udemy.com/share/10cYNP3@kmMu6MtneiRahbs6G2l9KQVdWBYhuwuya2g-91qU3t2WfPy0EE2rUodJIw05hU6aUg==/) como guía inicial. A partir de esa base, desarrollé Tobix como una aplicación propia, enfocada en seguir monedas, generar resúmenes con IA y entregar reminders nativos en Android e iOS.

Aplicación de seguimiento de criptomonedas para **Android e iOS**, construida con Kotlin Multiplatform y Compose Multiplatform. Permite seguir hasta cinco monedas, consultar sus movimientos y recibir un reminder cuando un nuevo resumen de Tobix está listo.

Proyecto de práctica, sin registro de usuario ni backend propio. Los datos de mercado se obtienen de CoinRanking y los comentarios del análisis se generan con Gemini.

<!-- Pega aquí, en su propia línea, la URL del video alojado en GitHub. -->

https://github.com/user-attachments/assets/df4308c8-20e1-48a5-82c2-0ae167f5c85d




## Funcionalidades

| Sección | Qué puedes hacer |
| --- | --- |
| **Mis monedas** | Consultar las monedas seguidas y acceder a sus detalles y a los ajustes de reminders. |
| **Explorar** | Ver el listado inicial de CoinRanking y actualizar los precios manualmente, sin buscador ni paginación. |
| **Detalle de moneda** | Consultar precio y variación, seguir o dejar de seguir la moneda y abrir su último resumen disponible. |
| **Mis resúmenes** | Consultar los análisis guardados en Room. El refresh vuelve a leer los datos locales. |
| **Detalle de resumen** | Ver el periodo analizado, los movimientos por moneda, el contexto de las últimas 24 horas y los posibles escenarios. |
| **Reminders** | Activarlos o desactivarlos y elegir una frecuencia de 4, 8 o 12 horas. |

Los escenarios de Tobix son comentarios sobre los datos disponibles, no garantías ni instrucciones de compra o venta.

## Cómo se genera un resumen

1. El ciclo comprueba la configuración, los permisos, el tiempo transcurrido y las monedas seguidas. También procesa las entregas que hayan quedado pendientes.
2. Consulta el historial de cada moneda en CoinRanking.
3. El código calcula los movimientos del periodo elegido y el contexto de las últimas 24 horas, validando los datos disponibles.
4. Gemini recibe esos datos para redactar un análisis conjunto de las monedas.
5. El resumen, su detalle y el estado de entrega `READY` se guardan juntos en Room.
6. Una vez persistido, se solicita el reminder nativo que permite abrir el resumen.

Android ejecuta el ciclo con WorkManager. iOS utiliza BackgroundTasks y presenta la alarma mediante AlarmKit. La frecuencia configurada guía el ciclo; la ejecución en segundo plano depende del sistema y no equivale a una hora exacta garantizada. La generación requiere conexión a internet y monedas seguidas; los resúmenes ya guardados pueden consultarse sin conexión.

## Tecnologías y arquitectura

- **Arquitectura:** Clean Architecture organizada por features, con Domain independiente de las implementaciones de Presentation y Data.
- **UI compartida:** Compose Multiplatform, Material 3 y tema claro/oscuro.
- **Presentación:** MVVM + MVI en toda la app: los ViewModels exponen `UiState`, reciben eventos y emiten side effects mediante Channels y Flows, manteniendo un flujo unidireccional de datos.
- **Navegación:** grafos de Navigation Compose con rutas tipadas.
- **Inyección:** Koin, con módulos por feature y por plataforma.
- **Red:** Ktor y Kotlin Serialization; clientes independientes para CoinRanking y Gemini.
- **Persistencia:** Room con SQLite integrado. Los ajustes pequeños de reminders utilizan SharedPreferences en Android y UserDefaults en iOS.
- **Pruebas:** reglas de análisis, repositorios, ViewModels y ciclo de reminders.

Cada feature agrupa `data`, `domain`, `presentation` y `di` según sus necesidades. `domain` contiene modelos, contratos de repositorios y casos de uso, sin depender de UI ni de las implementaciones de datos.

```text
composeApp/
  src/
    commonMain/
      kotlin/org/bavc/kpm/
        core/
          common/              # Resultados y contratos de error
          data/                # Red, Room y migraciones
          domain/              # Modelos y errores compartidos
          presentation/        # Componentes y tema de Tobix
          util/                # Formato y utilidades compartidas
        feature/
          analysis/            # Cálculos y análisis con Gemini
          coindetail/          # Detalle de moneda
          coins/               # Explorar
          followedcoins/       # Persistencia de monedas seguidas
          home/                # Scaffold y menú principal
          mycoins/             # Mis monedas
          navigation/          # Grafos y rutas
          notifications/       # Ciclo, entregas, reminder y ajustes
          splash/              # Entrada y permisos
          summaries/           # Listado de resúmenes
          summarydetail/       # Detalle de resumen
        di/                    # Composición de módulos Koin
      composeResources/        # Textos y fuente
    androidMain/               # Implementaciones nativas Android
    iosMain/                   # Implementaciones nativas iOS
    commonTest/                # Pruebas compartidas
    androidUnitTest/           # Pruebas unitarias ejecutadas en JVM
  schemas/                     # Historial de esquemas de Room

iosApp/                        # Host iOS, AlarmKit e íconos de Apple
```

Los providers de datos de ejemplo se conservan en `data/provider` como mocks. Los providers de resúmenes no están conectados al flujo real: la UI lee Room. Otros providers, como el menú y las instrucciones del análisis, sí forman parte de la aplicación.

La versión 8 de Room elimina las tablas del antiguo portafolio. Las migraciones conservan las monedas seguidas, los resúmenes y sus entregas. La clase `PortfolioDatabase`, el archivo `portfolio.db` y los identificadores de instalación mantienen sus nombres por compatibilidad; la aplicación se muestra como **Tobix**.

## Idiomas

La interfaz compartida y los textos nativos de la alarma de iOS están disponibles en inglés y español. La app selecciona el idioma según las preferencias del dispositivo, con inglés como respaldo; no necesita un selector dentro de la app.

- `composeResources/values/strings.xml`: inglés predeterminado.
- `composeResources/values-es/strings.xml`: español.
- `iosApp/iosApp/en.lproj` y `es.lproj`: botones nativos, intents y descripción del permiso de alarmas.

Los nuevos análisis de Gemini se generan en español si el idioma de la app es español y en inglés en los demás casos. La respuesta se guarda directamente en Room, sin otra petición de traducción. Cambiar el idioma del dispositivo traduce la interfaz, pero no traduce los resúmenes anteriores ni los mocks. El formato de fecha del resumen continúa siendo día/mes/año.

## Configuración local

### Requisitos

- Android Studio con soporte de Kotlin Multiplatform y su JDK integrado.
- Android SDK 36; el mínimo configurado para ejecutar la app es Android 7.0 (API 24).
- Para iOS: macOS, Xcode con SDK de iOS 26 y un simulador o dispositivo compatible. El deployment target actual es iOS 26.0.
- Claves propias de CoinRanking y Gemini para las funciones que consumen sus APIs.

### Claves de las APIs

Crea un archivo `local.properties` en la raíz del proyecto, o agrega estas entradas si ya existe. Conserva el `sdk.dir` que genere Android Studio:

```properties
COINRANKING_API_KEY=tu_clave_de_coinranking
GEMINI_API_KEY=tu_clave_de_gemini
```

Gradle genera la configuración compartida para Android e iOS durante la compilación. También se pueden proporcionar variables de entorno con esos mismos nombres; tienen prioridad sobre las propiedades locales.

`local.properties` está excluido de Git. Las claves se incluyen en la aplicación compilada porque el MVP consulta las APIs directamente; este mecanismo evita versionarlas en el código fuente, pero no las convierte en secretos dentro del binario.

## Ejecutar

### Android

Abre el proyecto en Android Studio, sincroniza Gradle y ejecuta la configuración de Android, o compila desde la raíz:

```sh
./gradlew :composeApp:assembleDebug
```

Si ejecutas Gradle desde una terminal, configura `JAVA_HOME` con el JDK que utiliza Android Studio.

### iOS

Abre `iosApp/iosApp.xcodeproj` en Xcode, selecciona el esquema `iosApp` y un simulador o dispositivo y ejecuta la app. También puedes usar la configuración de iOS de Android Studio.

Para un dispositivo físico, configura tu equipo de firma en Xcode. Si utilizas `TEAM_ID` en `iosApp/Configuration/Config.xcconfig`, conserva el identificador con el que ya instalaste la aplicación para acceder a sus datos existentes.

### Pruebas

```sh
./gradlew :composeApp:testDebugUnitTest
./gradlew :composeApp:iosSimulatorArm64Test
```

La segunda tarea requiere macOS, Xcode y un simulador compatible. Las pruebas unitarias utilizan datos controlados; no necesitan consumir las APIs reales. La presentación de alarmas y los permisos se comprueban además en dispositivos.

## Alcance del MVP

- Hasta cinco monedas seguidas simultáneamente.
- Listado inicial de monedas, sin búsqueda ni paginación.
- Sin autenticación, sincronización entre dispositivos ni backend propio.
- Resúmenes persistidos localmente, sin un límite de cantidad impuesto por la aplicación.
- No utiliza Material 3 Adaptive, pero funciona en portrait y landscape en celulares convencionales.

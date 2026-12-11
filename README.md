<p align="center">
  <img src="iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png" alt="Tobix logo" width="96" />
</p>

# Tobix

**English** | [Español](README.es.md)

This project started with the goal of learning Kotlin Multiplatform, using [this Udemy course](https://www.udemy.com/share/10cYNP3@kmMu6MtneiRahbs6G2l9KQVdWBYhuwuya2g-91qU3t2WfPy0EE2rUodJIw05hU6aUg==/) as an initial guide. From that foundation, I developed Tobix into my own application, focused on following coins, generating AI summaries, and delivering native reminders on Android and iOS.

A cryptocurrency tracking app for **Android and iOS**, built with Kotlin Multiplatform and Compose Multiplatform. Follow up to five coins, check their movements, and receive a reminder when a new Tobix summary is ready.

A practice project with no sign-in or custom backend. Market data comes from CoinRanking, and analysis commentary is generated with Gemini.

<!-- Paste the GitHub-hosted demo video URL on its own line here. -->


https://github.com/user-attachments/assets/294818c6-3f20-4bdf-be27-e9707a05ce6a






## Features

| Screen | What you can do |
| --- | --- |
| **My coins** | View followed coins, open their details, and access reminder settings. |
| **Explore** | Browse the initial CoinRanking list and manually refresh prices, without search or pagination. |
| **Coin details** | Check price and change, follow or unfollow a coin, and open its latest available summary. |
| **My summaries** | Browse analyses stored in Room. Refresh reloads local data. |
| **Summary details** | View the analysis period, individual coin movements, context from the last 24 hours, and possible scenarios. |
| **Reminders** | Enable or disable reminders and choose a 4-, 8-, or 12-hour frequency. |

Tobix scenarios describe the available data. They are not guarantees or instructions to buy or sell.

## How a summary is generated

1. The cycle checks settings, permissions, elapsed time, and followed coins. It also processes pending deliveries.
2. It requests each coin's price history from CoinRanking.
3. The code calculates movements for the selected period and the last 24 hours, validating the available data.
4. Gemini receives those inputs and writes a combined analysis of the coins.
5. The summary, its details, and the `READY` delivery state are saved together in Room.
6. Once the data is persisted, a native reminder is requested so the user can open the summary.

Android runs the cycle with WorkManager. iOS uses BackgroundTasks and presents alarms through AlarmKit. The selected frequency guides the cycle; background execution depends on the operating system and does not guarantee an exact delivery time. Generation requires an internet connection and followed coins. Previously saved summaries remain available offline.

## Technologies and architecture

- **Architecture:** Clean Architecture, organized by feature, with domain independent of presentation and data implementations.
- **Shared UI:** Compose Multiplatform, Material 3, and light/dark themes.
- **Presentation:** MVVM + MVI across the app: ViewModels expose `UiState`, receive events, and emit side effects through Channels and Flows, keeping a unidirectional data flow.
- **Navigation:** Navigation Compose graphs with typed routes.
- **Dependency injection:** Koin modules for each feature and platform.
- **Networking:** Ktor and Kotlin Serialization, with independent CoinRanking and Gemini clients.
- **Persistence:** Room with bundled SQLite. Small reminder settings use SharedPreferences on Android and UserDefaults on iOS.
- **Tests:** analysis rules, repositories, ViewModels, and the reminder cycle.

Each feature groups `data`, `domain`, `presentation`, and `di` as needed. The domain layer contains models, repository contracts, and use cases, without depending on UI or data implementations.

```text
composeApp/
  src/
    commonMain/
      kotlin/org/bavc/kpm/
        core/
          common/              # Results and error contracts
          data/                # Networking, Room, and migrations
          domain/              # Shared models and errors
          presentation/        # Tobix components and theme
          util/                # Formatting and shared utilities
        feature/
          analysis/            # Calculations and Gemini analysis
          coindetail/          # Coin details
          coins/               # Explore
          followedcoins/       # Followed coin persistence
          home/                # Main scaffold and menu
          mycoins/             # My coins
          navigation/          # Graphs and routes
          notifications/       # Cycle, deliveries, reminders, and settings
          splash/              # Entry point and permissions
          summaries/           # Summary list
          summarydetail/       # Summary details
        di/                    # Koin module composition
      composeResources/        # Localized strings and font
    androidMain/               # Native Android implementations
    iosMain/                   # Native iOS implementations
    commonTest/                # Shared tests
    androidUnitTest/           # Unit tests running on the JVM
  schemas/                     # Room schema history

iosApp/                        # iOS host, AlarmKit, and Apple icons
```

Sample data providers remain in `data/provider` as mocks. Summary providers are not connected to the production flow: the UI reads Room. Other providers, including the menu and analysis instructions, are part of the running application.

Room version 8 removes the original portfolio tables. Migrations preserve followed coins, summaries, and deliveries. The `PortfolioDatabase` class, `portfolio.db` filename, and installation identifiers retain their names for compatibility; the application is displayed as **Tobix**.

## Languages

The shared interface and native iOS alarm text support English and Spanish. The app follows device language preferences, with English as the fallback. There is no in-app language picker.

- `composeResources/values/strings.xml`: default English strings.
- `composeResources/values-es/strings.xml`: Spanish strings.
- `iosApp/iosApp/en.lproj` and `es.lproj`: native buttons, intents, and alarm permission descriptions.

New Gemini analyses are generated in Spanish when the app language is Spanish, or English otherwise. The response is stored directly in Room without an extra translation request. Changing the device language translates the interface, but does not translate previously saved summaries or mock data. Summary dates still use day/month/year formatting.

## Local setup

### Requirements

- Android Studio with Kotlin Multiplatform support and its bundled JDK.
- Android SDK 36. The configured minimum runtime is Android 7.0 (API 24).
- For iOS: macOS, Xcode with an iOS 26 SDK, and a compatible simulator or device. The current deployment target is iOS 26.0.
- Your own CoinRanking and Gemini API keys for features that call those services.

### API keys

Create `local.properties` in the project root, or add the following entries if the file already exists. Keep the `sdk.dir` entry generated by Android Studio:

```properties
COINRANKING_API_KEY=your_coinranking_key
GEMINI_API_KEY=your_gemini_key
```

Gradle generates the shared Android and iOS configuration during compilation. Environment variables with the same names are also supported and take precedence over local properties.

`local.properties` is excluded from Git. Keys are included in the compiled application because this MVP calls the APIs directly. This setup keeps them out of source files, but does not make them secret inside the binary.

## Run

### Android

Open the project in Android Studio, sync Gradle, and run the Android configuration, or build from the project root:

```sh
./gradlew :composeApp:assembleDebug
```

When running Gradle from a terminal, set `JAVA_HOME` to the JDK used by Android Studio.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode, select the `iosApp` scheme and a simulator or device, and run the app. You can also use the iOS run configuration in Android Studio.

For a physical device, configure your signing team in Xcode. If you use `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`, retain the identifier used for the existing installation to keep access to its data.

### Tests

```sh
./gradlew :composeApp:testDebugUnitTest
./gradlew :composeApp:iosSimulatorArm64Test
```

The second task requires macOS, Xcode, and a compatible simulator. Unit tests use controlled data and do not call the real APIs. Alarm presentation and permissions are also checked on devices.

## MVP scope

- Up to five followed coins at a time.
- An initial coin list, without search or pagination.
- No authentication, cross-device sync, or custom backend.
- Locally persisted summaries, without an application-enforced count limit.
- Does not use Material 3 Adaptive, but supports portrait and landscape on standard smartphones.

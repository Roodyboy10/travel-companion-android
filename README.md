# Travel Companion

An offline-first Android travel discovery and itinerary planner built with Kotlin and Jetpack Compose as a team project in the Computer Science Technology program at Dawson College. Users can search global destinations and attractions, check live weather forecasts, organize custom itineraries, save favorite locations locally, and listen to attraction details via Text-to-Speech.

Built in collaboration with [Nafimul Islam](https://github.com/Nafimul) and [Soufiane Salmane](https://github.com/Soulierman).

## Key Features

- **Destination & Attraction Discovery:** Search cities and points of interest powered by the OpenTripMap API, with external maps integration for turn-by-turn navigation.
- **Live Weather & 5-Day Forecasts:** Real-time weather conditions and multi-day forecasts via the OpenWeatherMap API.
- **Offline Persistence:** Favorites, custom itineraries, and saved attraction details are stored locally using Room, allowing full offline access.
- **Reactive State & Localization:** Built with MVVM architecture, Kotlin Coroutines, and `StateFlow`, supporting adaptive layouts (compact and wide screens) in both English and French.
- **Text-to-Speech & User Preferences:** Built-in Text-to-Speech narration for attraction descriptions and persistent user settings (Celsius/Fahrenheit units, category visibility) via Jetpack DataStore.

## Tech Stack

- **Language:** Kotlin 2.2
- **UI:** Jetpack Compose, Material 3 (Adaptive Navigation Suite), Coil 3
- **Architecture & DI:** MVVM, Repository Pattern, Hilt (Dagger), Kotlin Coroutines & `StateFlow`
- **Networking:** Retrofit 3, OkHttp, Kotlinx Serialization
- **Local Storage:** Room (SQLite), Preferences DataStore
- **Testing:** JUnit 4, Kotlinx Coroutines Test, MockWebServer, Compose UI Testing (21 JVM unit tests + 7 instrumented tests)

## Getting Started

### Prerequisites
- Android Studio (Ladybug / Quail or newer)
- JDK 21
- Android SDK (compileSdk 37, minSdk 30)

### API Key Configuration
1. Obtain free API keys from [OpenWeatherMap](https://openweathermap.org/api) and [OpenTripMap](https://opentripmap.io/).
2. Create or open `local.properties` in the project root (ignored by Git) and add:
   ```properties
   OPENWEATHERMAP_API_KEY=your_openweathermap_key
   OPENTRIPMAP_API_KEY=your_opentripmap_key
   ```
3. Sync Gradle and run the `app` configuration on an emulator or physical device.

### Running Tests
```bash
# Run local JVM unit tests
./gradlew testDebugUnitTest

# Run instrumented Room, DataStore, and Compose UI tests (requires running emulator/device)
./gradlew connectedDebugAndroidTest
```

## Acknowledgments & Licenses
- Developed as a Mobile Development course project at Dawson College.
- Navigation, adaptive layout, Room/DataStore persistence, Text-to-Speech, and coroutine testing patterns adapted from reference examples by Carlton Davis ([Modern Android Code](https://gitlab.com/modernandroidcode)).
- Destination data provided by [OpenTripMap](https://opentripmap.io/) and weather data by [OpenWeatherMap](https://openweathermap.org/).
- UI icons from [Pictogrammers](https://pictogrammers.com/) (Apache 2.0) and landmark photography via Wikimedia Commons (CC BY / CC BY-SA).
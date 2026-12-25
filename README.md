# Digikala Clone

An independent Android shopping app inspired by Digikala. The app uses Kotlin and Jetpack Compose and connects to an existing storefront backend. The modernization keeps the backend contract intact while improving the UI and client architecture.

## Features

- Home feed, category browsing and paginated product listings
- Product details, image gallery, comments, favorites and color selection
- Shopping basket, saved-for-later items, checkout and payment status handling
- Two-step sign-in, profile, addresses and order history
- Persian (RTL) and English (LTR) layouts, light and dark themes
- Debug-only preview screens with sample data, independent of the live backend

## Architecture and stack

The project uses a single application module organized by feature. ViewModels expose observable screen state; repositories handle network and local data access.

| Area | Technology |
| --- | --- |
| UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Async and state | Coroutines, Flow, AndroidX Lifecycle |
| Dependency injection | Hilt, KSP |
| Network | Retrofit, OkHttp, Gson |
| Local storage | Room, Preferences DataStore |
| Catalog and images | Paging 3, Coil |
| Testing | JUnit, Mockito, Compose UI tests |

See [architecture](docs/ARCHITECTURE.md) for the package layout and data flow.

## Getting started

Requirements: JDK 17, Android Studio, Android SDK Platform 35 and Build Tools 34.0.0. The Gradle wrapper is included.

```bash
git clone https://github.com/amirhr8/Digikala.git
cd Digikala
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Open the project in Android Studio and run on an emulator or device with API 21 or newer.

To connect the app to the storefront, copy `key.properties.example` to the ignored `key.properties` file and supply authorized client configuration. No live credentials are required to compile or run the unit tests. Do not commit credentials or signing keys. For setup details, see [build baseline](docs/BUILD_BASELINE.md).

### Preview without a backend

Install the debug APK on an emulator, then open the sample product showcase:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n ir.truelearn.digikala/.debug.DesignShowcaseActivity --es locale fa --ei page 1
```

The preview uses synthetic data and does not place orders or send authentication requests. See [visual verification](docs/VISUAL_VERIFICATION.md) for the other preview settings.

## Testing and limitations

The regression suite covers API serialization, navigation, catalog state, monetary calculations, session behavior and checkout callbacks. With an emulator running, execute `./gradlew :app:connectedDebugAndroidTest` for instrumentation tests.

Live sign-in and payment require an authorized backend environment. Server-side payment guarantees and credential migration are not established by the client tests. See [known issues](docs/KNOWN_ISSUES.md), [security notes](docs/SECURITY_REMEDIATION.md) and [authentication redesign](docs/AUTHENTICATION_REDESIGN.md) for remaining work.

## Documentation

- [Backend contract](docs/BACKEND_CONTRACT.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [Testing strategy](docs/TESTING_STRATEGY.md)
- [Home](docs/HOME_REDESIGN.md), [catalog](docs/CATEGORY_LISTING_REDESIGN.md), [product](docs/PRODUCT_DETAILS_REDESIGN.md), and [checkout](docs/BASKET_CHECKOUT_REDESIGN.md)

This is a portfolio and learning project, not an official Digikala application.

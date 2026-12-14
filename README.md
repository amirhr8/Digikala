# Digikala Clone

An Android e-commerce application inspired by [Digikala](https://www.digikala.com/), one of Iran's leading online shopping platforms.

This project is built with **Kotlin** and **Jetpack Compose**, with a focus on modern Android development practices, UI implementation, and maintainable application architecture.

## Overview

The goal of this project is to explore the development of a modern Android shopping application inspired by Digikala. It serves as a practical project for learning, experimenting with Android technologies, and improving software development skills.

## Tech Stack

- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose
- **Platform:** Android
- **Build System:** Gradle

## Getting Started

### Prerequisites

- Android Studio
- Android SDK Platform 35 and Build Tools 34.0.0
- JDK 17 for the Gradle wrapper

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/amirhr8/Digikala.git
   ```

2. Open the project in Android Studio.

3. Copy `key.properties.example` to `key.properties` in the project root. Supply the existing authorized client configuration privately. See [local setup](AGENTS.md#local-setup-and-verification) for environment variables and release signing.

4. Sync Gradle, then run the application on an Android emulator or a connected device.

See the [build baseline](docs/BUILD_BASELINE.md) for Windows commands, Google Maven recovery and verification results. The [project audit](docs/PROJECT_AUDIT.md), [backend contract](docs/BACKEND_CONTRACT.md) and [refactoring roadmap](docs/REFACTORING_ROADMAP.md) document modernization scope.

The [testing strategy](docs/TESTING_STRATEGY.md) explains how to run the credential-free JVM and Android regression suites. See the [test matrix](docs/REGRESSION_TEST_MATRIX.md) for protected behavior and open coverage.

The [dependency compatibility matrix](docs/DEPENDENCY_COMPATIBILITY_MATRIX.md) tracks the toolchain decisions. The [known issues](docs/KNOWN_ISSUES.md) record the checkout, basket and pricing defects for separate remediation.

## Project Goals

- Practice modern Android application development.
- Explore declarative UI development with Jetpack Compose.
- Improve code organization and maintainability.
- Build a practical e-commerce application for portfolio development.

## Acknowledgements

This project is inspired by [Digikala](https://www.digikala.com/). It is an independent educational project and is not affiliated with or endorsed by Digikala.

## Author

**Amir**

- GitHub: [@amirhr8](https://github.com/amirhr8)



*Built with Kotlin and Jetpack Compose.*

See the [Phase 2D security remediation](docs/SECURITY_REMEDIATION.md) for the verified constraints on payment, session storage and WebView navigation.

See the [Android architecture](docs/ARCHITECTURE.md) and [Phase 3 migration](docs/ARCHITECTURE_MIGRATION.md) for feature ownership, state, navigation and verification.

## Storefront design system

The incremental Material 3 design system uses licensed Vazirmatn typography, Persian RTL and English LTR. See the [design system](docs/DESIGN_SYSTEM.md), [component catalog](docs/COMPONENT_CATALOG.md), [emulator verification](docs/VISUAL_VERIFICATION.md) and [screen redesign roadmap](docs/UI_REDESIGN_ROADMAP.md).

## Home and main navigation

See [Home redesign](docs/HOME_REDESIGN.md) for the Persian-first feed, navigation, backend section mapping and device captures.

## Category and product listings

See [category and listing redesign](docs/CATEGORY_LISTING_REDESIGN.md) for the catalog layout, backend capabilities and emulator verification.

## Product Details

See [Product Details redesign](docs/PRODUCT_DETAILS_REDESIGN.md) for product capabilities, gallery, purchase interactions and emulator verification.

## Basket and checkout

See [Basket and checkout redesign](docs/BASKET_CHECKOUT_REDESIGN.md) for the Material 3 flow, payment state boundaries, emulator preview and regression results.

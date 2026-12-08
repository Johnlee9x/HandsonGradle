# Repository Guidelines

## Project Structure & Module Organization

HandsonGradle is a single-module Android app built with Kotlin, Jetpack Compose, and Material 3. The `:app` module keeps Kotlin sources in `app/src/main/java/com/duylee/handsongradle/`, with `MainActivity.kt` as the entry point and theme code under `ui/theme/`. The manifest lives in `app/src/main/AndroidManifest.xml`. Put strings, drawables, and launcher icons in the appropriate directories under `app/src/main/res/`.

Configure the app in `app/build.gradle.kts` and manage dependency and plugin versions in `gradle/libs.versions.toml`.

## Build, Test, and Development Commands

Run the Gradle wrapper from the repository root. The daemon configuration requests JDK 21. Install Android SDK Platform 36.1 and let Android Studio set the SDK location in `local.properties`. Keep that machine-specific file out of commits.

- `./gradlew :app:assembleDebug` builds the debug APK.
- `./gradlew :app:installDebug` installs it on a running emulator or connected device. Launch the app from the device or use Android Studio’s Run action.
- `./gradlew :app:testDebugUnitTest` runs local JVM tests.
- `./gradlew :app:connectedDebugAndroidTest` runs instrumented tests on a connected device or emulator.
- `./gradlew :app:lintDebug` runs Android Lint on the debug variant.

## Coding Style & Naming Conventions

Use four spaces for Kotlin and Gradle Kotlin DSL indentation. Use PascalCase for classes and UI composables, lower camel case for ordinary functions and properties, and lowercase snake_case for Android resource names. Follow existing Compose patterns by giving reusable UI components a `modifier: Modifier = Modifier` parameter.

## Testing Guidelines

Place JUnit 4 tests in `app/src/test/java/` and AndroidX instrumentation tests in `app/src/androidTest/java/`. Mirror the production package and use descriptive test names such as `addition_isCorrect`. Use the configured AndroidJUnitRunner for device tests and Compose test APIs for UI behavior. There is no configured coverage threshold. Cover behavior changes in the appropriate test suite.

## Commit & Pull Request Guidelines

Use short, imperative commit subjects. In pull requests, describe the change and its purpose, link related issues when available, and report which checks you ran. Include screenshots for visible UI changes.

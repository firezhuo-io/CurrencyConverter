# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

All commands run from the project root. On Windows, use `gradlew.bat` instead of `./gradlew`.

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests (JUnit 4, under app/src/test/)
./gradlew testDebugUnitTest

# Run a single unit test class
./gradlew testDebugUnitTest --tests "com.firezhuo.currencyconverter.ExampleUnitTest"

# Run instrumented tests (requires connected device/emulator, under app/src/androidTest/)
./gradlew connectedDebugAndroidTest

# Lint
./gradlew lint

# Clean
./gradlew clean
```

## Project Overview

Currency Converter Android app — currently a **fresh Android Studio template**, not yet implemented. The app will convert currencies using the free Frankfurter API (`https://api.frankfurter.app`).

## Tech Stack & Configuration

- **Language:** Kotlin 2.2.10, **JDK:** 21 (auto-resolved via foojay toolchain), **Gradle:** 9.4.1, **AGP:** 9.2.1
- **UI:** Jetpack Compose + Material Design 3 (BOM `2026.02.01`)
- **Compile/Target SDK:** 36 (minApiLevel 1), **Min SDK:** 24
- **Dependencies managed via version catalog:** `gradle/libs.versions.toml` — add new libraries here, then reference using `libs.<alias>` in `build.gradle.kts`.
- **Repository mode:** `FAIL_ON_PROJECT_REPOS` — all repository declarations live in `settings.gradle.kts`.
- **Kotlin code style:** `official` (set in `gradle.properties`).

## Architecture (as specified by BuildGuide.md)

The app follows **MVVM with Unidirectional Data Flow (UDF)**:

- **Model layer:** Retrofit2 + OkHttp3 + Gson → `ApiService` interface, `CurrencyRepository` with `runCatching` for error handling.
- **ViewModel layer:** `CurrencyViewModel` exposing `StateFlow<CurrencyUiState>` where `CurrencyUiState` is a `sealed interface` with `Loading`, `Success`, `Error` variants.
- **View layer:** Compose Material 3 — `CurrencyScreen` composable observes state via `collectAsStateWithLifecycle()`.

## Package Structure

```
com.firezhuo.currencyconverter/
  MainActivity.kt               — Single activity, edge-to-edge, hosts CurrencyScreen
  ui/theme/                     — Material 3 theme (Color, Type, Theme)
  data/                         — (to be created) ApiService, RetrofitClient, CurrencyRepository, CurrencyResponse
  ui/screen/                    — (to be created) CurrencyScreen composable
  viewmodel/                    — (to be created) CurrencyViewModel
```

## Development Plan (from BuildGuide.md)

The app is to be built in **5 sequential steps**, each requiring review before proceeding to the next:

1. **Dependencies & config** — add Retrofit2, Gson, ViewModel Compose, Coroutines Android to `app/build.gradle.kts` and version catalog; add INTERNET permission to `AndroidManifest.xml`.
2. **Network & data model** — `CurrencyResponse`, `ApiService` (Frankfurter API), `RetrofitClient`, `CurrencyRepository`.
3. **ViewModel** — `CurrencyViewModel` with `sealed interface CurrencyUiState`, `fetchRates()`, `updateAmount()`, `swapCurrencies()`.
4. **Compose UI** — `CurrencyScreen` with Scaffold/TopAppBar, ElevatedCard, ExposedDropdownMenuBox, Decimal keyboard, Swap button, Loading/Error states.
5. **Main integration** — wire ViewModel into `MainActivity`, finalize edge-to-edge.

Progress: **Step 0** — nothing has been implemented yet.

## Key Patterns to Follow

- Use `runCatching` in the repository layer to wrap Retrofit calls; the ViewModel maps `Result` → `CurrencyUiState`.
- Input validation: amounts must be numeric/decimal only, max 2 decimal places.
- Supported currencies (hardcoded list): USD, EUR, GBP, JPY, CNY, AUD, CAD.
- Add new Gradle dependencies to `libs.versions.toml` first, then reference in `app/build.gradle.kts` via `libs.xxx`.
- Network calls are suspend functions; launch them in `viewModelScope`.

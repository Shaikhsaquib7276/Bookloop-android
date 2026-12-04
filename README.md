# BookLoop Android

Native Android companion for the BookLoop second-hand book marketplace.

- **Platform:** Android
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture direction:** MVVM, repository pattern, Retrofit API client
- **Backend:** Existing BookLoop Node.js / Express service

## Current status

This is the first native Android foundation. It includes an interactive Compose marketplace shell with Home, Explore, Academic Finder, Wishlist, and Profile tabs, sample catalogue data, project configuration, and a GitHub Actions APK build.

**The current catalogue is demo data.** The existing website routes primarily render EJS/HTML and use Passport sessions. The Android app will not pretend those routes are JSON APIs. Live sign-in, listings, wishlist, cart, academic matching, nearby search, and checkout will be connected after we add and verify versioned JSON API endpoints in the backend.

## Open in Android Studio

1. Clone this repository.
2. Open the project root in Android Studio.
3. Install the Android SDK platform and build tools requested by Gradle if prompted.
4. Sync Gradle and run the `app` configuration on an emulator or USB-connected Android phone.

The GitHub Actions workflow generates the Gradle wrapper and builds a debug APK.

## Build from a terminal

Use JDK 17, Android SDK Platform 36, and Gradle 8.13.

First generate the standard Gradle wrapper:

```bash
gradle wrapper --gradle-version 8.13 --distribution-type bin
```

macOS/Linux:

```bash
./gradlew :app:assembleDebug
```

Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## API integration plan

See [docs/API_INTEGRATION.md](docs/API_INTEGRATION.md) before connecting the app to the existing backend. Do not put MongoDB credentials, payment secrets, or other server secrets in the Android client.

## Existing web project

[BookLoop MERN website](https://github.com/Shaikhsaquib7276/Booklooop) · [Live website](https://booklooop.onrender.com/)

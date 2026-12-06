# BookLoop Android

Native Android companion for the BookLoop second-hand book marketplace, built with Kotlin, Jetpack Compose and Material 3.

## Repositories
- Android: this repository
- MERN website/backend: https://github.com/Shaikhsaquib7276/Booklooop
- Website: https://booklooop.onrender.com/

## Current foundation
- Native marketplace UI and navigation
- Retrofit/OkHttp API client and DataStore session storage
- Login/session restore/logout
- Marketplace catalogue, search and category filtering
- Wishlist
- Sell listing form with photo picker and pickup coordinates
- Nearby Book Radar manual-coordinate search
- Academic results screen
- GitHub Actions debug APK workflow

These flows are under active development and are not yet a fully tested feature-parity release. See docs/FEATURE_PARITY.md for the full status of every website capability.

## Environment
Follow docs/ENVIRONMENT_SETUP.md. Keep MongoDB, Cloudinary, payment-provider and session secrets on the backend. Configure the Android API address in the private project-root local.properties file using local.properties.example as a reference.

## Open and run in Android Studio
1. Install Android Studio, JDK 17 and Android SDK Platform 36.
2. Clone/download this repository.
3. In Android Studio choose File > Open and select the repository root (the folder containing settings.gradle.kts).
4. Wait for Gradle sync and install any requested SDK components.
5. Add BOOKLOOP_API_BASE_URL to the root local.properties, preserving sdk.dir.
6. Start an API 26+ emulator or connect an Android phone with USB debugging enabled.
7. Select the app run configuration and press Run.

## Build a debug APK

Windows PowerShell:
    .\gradlew.bat :app:assembleDebug

macOS/Linux:
    ./gradlew :app:assembleDebug

APK output:
    app/build/outputs/apk/debug/app-debug.apk

Install on a connected device:
    adb install -r app/build/outputs/apk/debug/app-debug.apk

A successful latest-commit build also uploads a bookloop-debug-apk artifact in the GitHub Actions tab. Do not use an artifact from a failed, cancelled or older build as proof of the latest app.

## Security
Never embed MongoDB URI, Cloudinary API secret, Razorpay/Cashfree private keys, Firebase server credentials or Express session secret in the Android app. Payment creation and verification remain server-authoritative.

## Important
The app is a foundation, not yet a completed website-feature-parity release. Registration/OTP, profile editing, listing management, cart/checkout, orders, reservations, exchanges, notifications, full academic request flows, GPS/maps, admin tools, release signing and physical-device testing remain to be completed.

# BookLoop environment and secrets setup

## Backend environment (MERN website repository)
In the Booklooop repository, copy .env.example to a private .env file and fill values locally or in the hosting provider's environment-variable dashboard.

Required server settings:
- MONGO_URL: MongoDB connection string
- SESSION_SECRET: long random session secret
- CLOUD_NAME, CLOUD_API_KEY, CLOUD_API_SECRET: Cloudinary credentials
- FIREBASE_API_KEY: server-side Firebase Identity Toolkit key
- RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET: Razorpay credentials when enabled

Optional:
- CASHFREE_APP_ID, CASHFREE_SECRET_KEY, CASHFREE_ENV
- BREVO_API_KEY, NOTIFICATION_EMAIL_FROM, NOTIFICATION_EMAIL_FROM_NAME
- PORT and BOOKLOOP_BASE_URL

Use sandbox/test payment credentials during development. Never commit the real .env file.

## Android API address
The Android app does not need MongoDB, Cloudinary secret, Razorpay secret, Cashfree secret or Express session secret. These stay on the backend.

1. Open the Android project in Android Studio.
2. Open the project-root local.properties file (Android Studio already uses it for sdk.dir).
3. Preserve the existing sdk.dir line and add:
   BOOKLOOP_API_BASE_URL=https://YOUR-DEPLOYED-HOST/api/v1/
4. Replace the placeholder with your deployed HTTPS backend URL.
5. Sync Gradle and rebuild.

For an Android emulator connecting to a backend running on your development computer, the host address is 10.0.2.2 rather than localhost. A debug-only cleartext configuration may be needed for local HTTP; production must use HTTPS.

The Gradle build reads BOOKLOOP_API_BASE_URL into BuildConfig. The fallback points to the existing BookLoop Render API.

## Firebase Android OTP (remaining implementation)
When native Firebase Phone Auth is added:
- Register the Android application ID from app/build.gradle.kts in the same Firebase project.
- Download the Firebase Android configuration file from Firebase and put it in the app module as instructed by Firebase setup.
- Enable Phone sign-in and configure test phone numbers.
- Add SHA-1/SHA-256 signing fingerprints as required.
- Firebase client configuration is not a substitute for protecting privileged server secrets.

## Payments
Razorpay and Cashfree private keys are server-only. Android requests a server-created order and submits the provider result for backend verification. Never put payment secrets in Kotlin, resources, BuildConfig, local.properties or the APK.

## Release safety
Use HTTPS, configure secrets in the backend hosting dashboard, keep .env/local.properties/signing keys private, use a separate release signing key, and test all checkout flows before enabling live payments.

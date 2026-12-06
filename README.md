# BookLoop Android

Native Android app for the BookLoop second-hand book marketplace.

- Kotlin, Jetpack Compose and Material 3
- Retrofit + OkHttp for JSON API calls
- DataStore for local session storage
- Coil for listing photos
- Minimum Android 8.0 (API 26), compile SDK 36, JDK 17

## Implemented in this milestone

- Live public catalogue from `https://booklooop.onrender.com/api/v1/books`
- Server-side search and category filters
- Existing BookLoop username/email and password login
- Bearer access token and refresh-token storage
- Server-synced wishlist
- Profile display and sign out
- Academic and nearby endpoints available in API/repository layer
- GitHub Actions debug APK build

## Backend

The companion API is in the separate [BookLoop website repository](https://github.com/Shaikhsaquib7276/Booklooop), under `/api/v1`. Existing EJS website routes are preserved.

Key routes:
- `GET /health`
- `POST /auth/login`
- `POST /auth/register` (requires verified Firebase phone OTP)
- `POST /auth/refresh`
- `POST /auth/logout`
- `GET /auth/me`
- `GET /books`, `GET /books/:id`
- `GET /me/wishlist`, `PUT /me/wishlist/:bookId`, `DELETE /me/wishlist/:bookId`
- `POST /books` (authenticated multipart listing with pickup coordinates)
- `GET /academic/books`
- `GET /nearby-books?lat=...&lng=...&radius=...`
- Razorpay order creation and verification routes; server-side verification remains authoritative

Access tokens expire after one hour. Refresh tokens are random, stored hashed in MongoDB, expire after 30 days, rotate on refresh, and can be revoked on logout.

## Build

Open the project root in Android Studio, allow Gradle sync, then run on an emulator or connected Android phone.

Windows:
```powershell
.\gradlew.bat :app:assembleDebug
```

macOS/Linux:
```bash
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds and uploads a debug APK artifact on pushes and pull requests to `main`.

## Not yet complete

- Firebase Android OTP registration UI
- Book listing creation and photo upload screen
- Full academic result/request screens
- Nearby map and runtime location permission
- Native cart and payment checkout UI
- Refresh-token retry interceptor and encrypted token storage hardening

Never put MongoDB credentials or payment secrets in the APK.

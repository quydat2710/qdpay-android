# QDpay Android App

Jetpack Compose client for the QDpay e-wallet backend (`d:\QDpay\qdpay-backend`). First increment:
full Auth flow (register/OTP/PIN/login), mocked eKYC capture (CameraX), and Wallet
(balance/transfer/deposit/withdraw/history) — matching everything the backend currently supports.

## Stack

- Kotlin 2.2.20, Jetpack Compose (BOM 2026.06.01), Navigation-Compose 2.9.8 (type-safe routes)
- Hilt 2.57.2 for DI, Retrofit 2.12.0 + OkHttp 4.12.0 + kotlinx.serialization for networking
- CameraX 1.6.1 for KYC document capture, `androidx.security:security-crypto` (EncryptedSharedPreferences) for token storage
- AGP 8.13.2, Gradle 8.14.5, `minSdk 26` / `compileSdk = targetSdk = 36`

## Prerequisites

- JDK 21+, Android SDK with platform 36 + build-tools installed (Android Studio will fetch these automatically on first sync if missing)
- The backend running locally first (`cd ../qdpay-backend && mvn spring-boot:run`) — see its own README for setup

## Running it

The Gradle wrapper is already generated and committed (`./gradlew` / `gradlew.bat`) — no global Gradle install needed.

```sh
./gradlew assembleDebug   # build the debug APK
./gradlew test            # run ViewModel unit tests (JVM only, no device needed)
```

To actually see the UI: open the project in Android Studio and run it on an emulator or device —
this hasn't been done from this session (no AVD was configured and no device was connected here),
so **please do a visual pass** before considering any screen done.

### Pointing the app at your backend

`BuildConfig.BASE_URL` is set per build type in `app/build.gradle.kts`:
- **Emulator** (default, debug build): `http://10.0.2.2:8080/` — `10.0.2.2` is the emulator's own
  alias for the host machine's `localhost`. Works out of the box if you're running an AVD.
- **Physical device**: `10.0.2.2` won't resolve. Change `BASE_URL` to your machine's LAN IP (e.g.
  `http://192.168.1.23:8080/`), make sure the backend is reachable on your LAN (Spring Boot binds
  to `localhost` only by default — you'd need `server.address=0.0.0.0` and a Windows Firewall
  rule), and add that IP to `app/src/debug/res/xml/network_security_config_debug.xml` (cleartext
  HTTP is blocked by default on Android 9+, that file is the debug-only allowlist).

Cleartext HTTP is only permitted in the **debug** build type (`src/debug/` source set) — the
release manifest has no such override, so a release build would require real HTTPS.

## Architecture notes

- **Auth token flow**: `TokenStore` (encrypted prefs) holds access/refresh tokens. A plain OkHttp
  `Interceptor` auto-attaches the access token to every request except the public auth endpoints;
  a separate `AuthAuthenticator` transparently refreshes an expired access token on 401 (single-
  flight via a mutex) and retries, or clears the session and lets `QdpayNavGraph` redirect to
  Login if the refresh token itself is invalid.
- **Error handling**: `ApiResponse<T>.unwrap()` throws `ApiException(code, message)` on
  `success:false`; `ErrorMapping.kt` maps known backend error codes to friendly copy everywhere.
- **Navigation**: one `LaunchedEffect` in `QdpayNavGraph` observes `TokenStore.isLoggedIn` globally
  and is the single place that redirects to Login — covers both an explicit logout and an
  involuntary one (expired refresh token), so no screen needs its own logout-navigation callback.
- **KYC capture**: one screen (`KycCaptureScreen`), internal step state (FRONT → BACK → SELFIE →
  REVIEW) rather than three separate routes, using a shared `CameraCaptureView` composable.

## Known gaps

- **No counterparty name/phone in transaction history** — the backend's `WalletTransactionResponse`
  doesn't return who a transfer was with, only `direction` (SENT/RECEIVED). History rows show
  "Transfer sent/received" rather than a name. This is a backend limitation, not a client bug —
  would need a backend change to fix properly.
- No instrumented/UI tests (would need a device/emulator — see "Running it" above).
- No biometric unlock, no offline support, no push notifications.
- Release build's `BASE_URL` is a placeholder (`https://TODO-not-deployed-yet/`) — nothing is
  deployed anywhere yet.

## A version-compatibility note for next time

Hilt, AndroidX Core/Lifecycle, and `hilt-navigation-compose` have very recently (as of the
versions current when this was built) started requiring **AGP 9.0+** in their newest releases —
e.g. Hilt 2.60.1 and androidx.core 1.19.0 both refused to build against AGP 8.x. AGP 9 itself is
brand new (Jan 2026) and removes the separate `org.jetbrains.kotlin.android` plugin entirely in
favor of built-in Kotlin support (a real migration, not just a version bump — see
`android.builtInKotlin=false` in Gradle's release notes if you ever want to opt back out).
This project deliberately stayed one AGP major behind (**8.13.2**) and used the last
AGP-8-compatible versions of the affected libraries (Hilt 2.57.2, core-ktx 1.18.0, lifecycle
2.10.0, hilt-navigation-compose 1.3.0) to avoid taking on that migration here. **When picking
this project back up, check whether newer stable versions of these specific libraries have added
AGP 8.x support back, or whether it's worth doing the AGP 9 migration properly** — don't just bump
version numbers blindly, several of them will break the build again for the same reason.

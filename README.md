# SynchroStream

> **Standalone Repository:** `SynchroStream` is maintained independently from `iZ-MuZic` and shares the deployed `$0` Cloudflare Workers + D1 rewards/vault backend (`REWARDS_BACKEND_URL=https://iz-muzic-rewards.stonewall2293221231-67c.workers.dev`) using Firebase project `tryagain-5d7c2`.

Cross-platform Android (Kotlin / Jetpack Compose) application combining **multi-cloud API key vaulting**, **streaming analytics**, **federated subscription rewards**, and **Gemini / Pollux AI assistants** backed by Firebase.

## Architecture & Key Modules

| Package | Responsibility |
| --- | --- |
| `com.synchrostream.app.security` | Hardware-backed AES-256-GCM encryption (`CryptoUtils`, `AndroidKeyStoreKeyProvider`) and Firebase App Check configuration (`AppCheckConfig`). |
| `com.synchrostream.app.data.repository` | Firestore-backed streaming/backup repositories (`StreamingRepository`, `ApiKeyRepository`) plus HTTPS Cloudflare Workers + D1 client (`CloudflareBackendClient`, `RewardsRepository`). |
| `com.synchrostream.app.ai` | Gemini & Pollux chat and AI music studio ViewModels (`GeminiChatViewModel`, `PolluxChatViewModel`, `MusicGeneratorViewModel`). |
| `com.synchrostream.app.ui.screens` | Jetpack Compose Material 3 screens (`CloudVaultScreen`, `StreamingAnalyticsScreen`, `FederatedRewardsScreen`, `MusicStudioScreen`, `GeminiChatScreen`, `PolluxChatScreen`, `AuthScreen`). |

## Security Model

- **Hardware-Backed Per-Device Keys:** `CryptoUtils` provisions and retrieves a per-device 256-bit AES-GCM secret key in `AndroidKeyStore` (`KeyGenParameterSpec` with `BLOCK_MODE_GCM`, `ENCRYPTION_PADDING_NONE`, and `setRandomizedEncryptionRequired(true)`).
- **Random IV per Encryption:** Every `encryptPayload` invocation generates a fresh 12-byte GCM IV via the JCA/Keystore provider and prepends it to the authenticated ciphertext (`Base64(IV || ciphertext || 128-bit GCM tag)`).
- **Fail-Closed Design:** Encryption and decryption never fall back to hardcoded keys or plaintext Base64. Any Keystore failure, malformed input, or GCM authentication tag mismatch throws `CryptoException` (`GeneralSecurityException`), and callers refuse to persist unencrypted secrets.
- **Injectable `KeyProvider`:** Unit tests inject an ephemeral in-memory `KeyProvider` (never a static/hardcoded key) to exercise AES-256-GCM encryption, IV uniqueness, tamper detection, and fail-closed behavior on the JVM.

## Build & Test

### Prerequisites

- **JDK 21** (required for AGP 9.1.1 / Gradle 9.3.1 / Android SDK 36)
- **Gradle 9.3.1** (or Android Studio Ladybug / Meerkat+)
- **Android SDK 36**

### Local Setup

```bash
cp .env.example .env
# Edit .env locally (never commit .env):
#   REWARDS_BACKEND_URL=https://iz-muzic-rewards.stonewall2293221231-67c.workers.dev
#   (and GEMINI_API_KEY only if calling the Gemini API directly)

# Download real google-services.json (git-ignored) from Firebase project tryagain-5d7c2:
firebase apps:sdkconfig android 1:671402798702:android:e46a38ca821deec00a807f --project tryagain-5d7c2 -o app/google-services.json
```
*(Template structure: `app/google-services.json.example`, registered package `com.synchrostream.app`.)*

### Run Unit Tests & Lint

```bash
gradle testDebugUnitTest lintDebug
```

> **Note on Firestore Emulator Tests:** `ApiKeyRepositoryRuleTest` runs automatically when the local Firebase Emulators (`127.0.0.1:8085` for Firestore and `127.0.0.1:9099` for Auth, configured in `firebase.json`) are active, and is skipped cleanly during offline unit test runs.

To execute the Firestore emulator rule tests locally:

```bash
firebase emulators:exec "gradle testDebugUnitTest --tests com.synchrostream.app.ApiKeyRepositoryRuleTest"
```

## Related Repositories

- [`iZ-MuZic`](https://github.com/2298741867/iZ-MuZic) — Consolidated Android music, listening-location, Pollux AI, and WARP+ telemetry repository (merging `iZ_Synchonicity` and `iZ_world-music`).

## License

Licensed under the Apache License, Version 2.0 — see [LICENSE](LICENSE).

# Telegram Group Leaver — Android

A native Android app to bulk-leave Telegram groups and channels. Built with Kotlin + Jetpack Compose + TDLib.

> The Windows desktop version lives at [jakenguyen2408-vn/telegram-group-leaver](https://github.com/jakenguyen2408-vn/telegram-group-leaver)

## Features

- Login with phone number, OTP, and optional 2FA
- View all your groups, supergroups, and channels
- Multi-select with search/filter
- Bulk leave with real-time progress
- Rate-limit aware — auto-pauses on flood wait, resumes automatically
- Credentials stored in **Android EncryptedSharedPreferences** — never in plaintext
- No analytics, no remote servers, no third-party SDKs

## Setup

### Requirements

- Android Studio (latest stable)
- Android SDK API 26+ (Android 8.0)
- A Telegram **API ID** and **API Hash** — get them free at [my.telegram.org/apps](https://my.telegram.org/apps)

### 1. Download TDLib

TDLib is Telegram's official client library. It's too large for Git — download it first:

**Windows (PowerShell):**
```powershell
powershell -ExecutionPolicy Bypass -File scripts\download-tdlib.ps1
```

**macOS / Linux:**
```bash
bash scripts/download-tdlib.sh
```

This places `tdlib.aar` in `app/libs/`.

### 2. Open in Android Studio

```bash
git clone https://github.com/jakenguyen2408-vn/tg-group-leaver-android.git
cd tg-group-leaver-android
# Then open the folder in Android Studio
```

### 3. Build & Run

- Connect an Android device (API 26+) or start an emulator
- Press **Run** in Android Studio
- On first launch: enter your API ID and API Hash
- Sign in with your phone number

### Build a release APK

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

## Architecture

```
app/
├── data/
│   ├── SecureStorage.kt       # EncryptedSharedPreferences wrapper
│   ├── TdlibClient.kt         # TDLib init + coroutine-friendly send()
│   └── TelegramRepository.kt  # Auth, groups fetch, leave flow
├── viewmodel/
│   ├── AuthViewModel.kt       # API setup → phone → code → 2FA → authorized
│   ├── GroupsViewModel.kt     # Groups list, search, multi-select
│   └── LeaveViewModel.kt      # Real-time leave progress
└── ui/
    ├── screens/
    │   ├── ApiSetupScreen.kt
    │   ├── LoginScreen.kt
    │   ├── GroupsScreen.kt
    │   ├── LeaveProgressScreen.kt
    │   └── SettingsScreen.kt
    ├── navigation/
    │   └── AppNavigation.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Security

- API credentials stored in **EncryptedSharedPreferences** (AES-256-GCM)
- TDLib database stored in private app storage (`filesDir`) — inaccessible to other apps
- Network security config disables cleartext HTTP
- No hardcoded credentials anywhere in the codebase
- `*.keystore` and `keystore.properties` are gitignored

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material3 |
| Navigation | Navigation Compose |
| Telegram API | TDLib (official C++ library) |
| Security | AndroidX Security Crypto |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle 8.7 / AGP 8.5 |

## Play Store

> Coming soon — see [APPSTORE_PROMPT.md](../telegram-group-leaver/APPSTORE_PROMPT.md) for the full publishing guide.

## License

MIT

# DyllTube

DyllTube is a fork of [YTXTube](https://github.com/Koustubh12345/YTXTube) (itself based on [FlashTube](https://github.com/JustaThinker/FlashTube)), licensed under **GPL-3.0**.
Original copyright and credit belong to the upstream authors; see `LICENSE`.

## Changes from YTXTube 2.2.0

- Renamed to **DyllTube** (new application id `com.dyll.dylltube`).
- **Google sign-in removed.** The app is always signed out; sessions saved by older builds are erased on start.
  Features that need an account (Library, subscriptions, likes, Watch later, comments, live chat) are gone or read-only.
- **Old colour themes removed**, replaced by a **Material 3** theme: wallpaper-based Material You colours (Android 12+) and the Material 3 baseline scheme, in light, dark and AMOLED.
- In-app updater disabled so it can never install upstream YTXTube releases.
- Upstream release keystore removed; sign your own builds.

## Build

```
./gradlew :app:assembleRelease
```

The APK is written to `app/build/outputs/apk/release/app-release.apk`.
To sign with your own key, put a keystore at `app/release.keystore` and set `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Base [FlashTube](https://github.com/JustaThinker/FlashTube)

Licensed under GPLv3. See [LICENSE](LICENSE).

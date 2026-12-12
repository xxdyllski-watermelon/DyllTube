<img width="720" height="1608" alt="18666" src="https://github.com/user-attachments/assets/b7e7ffa6-2163-413b-ba48-d852b053c4d7" />
<img width="720" height="1608" alt="18314" src="https://github.com/user-attachments/assets/d1e79f58-4f21-4881-b7ea-b76ec5a6c798" />
<img width="720" height="1608" alt="18662" src="https://github.com/user-attachments/assets/b4d4ff06-630e-4300-995b-668f838f1093" />
# DyllTube

DyllTube is a fork of [YTXTube](https://github.com/Koustubh12345/YTXTube) (itself based on [FlashTube](https://github.com/JustaThinker/FlashTube)), licensed under **GPL-3.0**.
Original copyright and credit belong to the upstream authors; see `LICENSE`.

## Whats New? 

- **DyllTube** (new application id `com.dyll.dylltube`).
- **Google sign-in removed.** The app is always signed out; sessions saved by older builds are erased on start.
  Features that need an account (Library, subscriptions, likes, Watch later, comments, live chat) are gone or read-only.
- **Old colour themes removed**, replaced by a **Material 3** theme: wallpaper-based Material You colours (Android 12+) and the Material 3 baseline scheme, dark and AMOLED. Have 15 pallete color theme on settings, - add **Liquid Glass style Home, Music, Short and Download. See all features on Settings**.
- Upstream release keystore removed; sign your own builds.

## Build

```
./gradlew :app:assembleRelease
```

## Base [FlashTube](https://github.com/JustaThinker/FlashTube)

Licensed under GPLv3. See [LICENSE](LICENSE).

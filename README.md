# Screenshot

<img width="720" height="1608" alt="18662" src="https://github.com/user-attachments/assets/7afec0aa-39bb-44b4-8bfd-1c7761ccffd7" />
<img width="720" height="1608" alt="18314" src="https://github.com/user-attachments/assets/666bbda9-8584-4999-80c3-ea06654170c2" />
<img width="720" height="1608" alt="18664" src="https://github.com/user-attachments/assets/64f50d43-bcfb-4566-a244-5329c0476613" />
<img width="720" height="1608" alt="18684" src="https://github.com/user-attachments/assets/c8b74ee6-fb27-465c-b904-6cc84b0c159e" />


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

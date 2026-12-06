<p align="center">
  <img src="assets/brand/ritmotu-play-icon-512.png" alt="Ritmotu logo" width="112" />
</p>

<h1 align="center">Ritmotu – TV Remote</h1>

<p align="center"><b>Every TV. One tap.</b><br/>
A fast, private phone remote for Android TV, Google TV and Fire TV devices, all over your home Wi-Fi.</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%208.0%2B-0F1226" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-FF5A4E" />
  <img alt="Status" src="https://img.shields.io/badge/status-early%20development-19C3B1" />
</p>

---

## About
Ritmotu turns your Android phone into a remote for the TV in front of you. It finds TVs on your local network, pairs securely, and sends key presses and text straight from phone to TV. There's no account, no cloud and no IR blaster.

> **Project status:** early development. Core connection components are being built and tested; the app is not yet available on Google Play.

## Features
| | Feature |
|---|---|
| 🔍 | Automatic discovery of TVs on your Wi-Fi, plus manual IP entry |
| 🔐 | Secure pairing with Android TV and Google TV (TLS, on-screen code) |
| 🔥 | Fire TV support over network ADB, with guided setup |
| 🎮 | D-pad, OK, Back, Home, Menu, volume, mute, power and media keys |
| 👆 | Touchpad mode with swipe gestures |
| ⌨️ | Type on your phone to search on your TV |
| 📺 | Multiple saved TVs and one-tap switching |
| 🧩 | Home-screen widget and quick-settings tile |
| 🌗 | Light and dark themes, haptics and TalkBack support |

## Supported devices
- **Android TV and Google TV:** devices with the built-in remote service (pairing code shown on the TV)
- **Amazon Fire TV (Fire OS):** requires *Developer options → ADB debugging* turned on once
- **Not supported:** Fire TV devices on Vega OS, Roku, Samsung Tizen, LG webOS, Apple TV

Your phone and TV must be on the same Wi-Fi network.

## Privacy
Ritmotu is local-only by design:
- Remote commands go **directly from your phone to your TV**. Nothing is sent to our servers or anyone else's.
- **No personal data** is collected, and there are no ads and no analytics.
- Pairing keys are stored in the Android Keystore and are excluded from cloud backup.

Read the full [Privacy Policy](docs/legal/privacy-policy-public.md).

## Building from source
**Requirements:** JDK 17, Android SDK (compileSdk 37), Android Studio or the command line.

```bash
git clone <repository-url>
cd Ritmotu
./gradlew assembleDebug          # build the debug APK
./gradlew testDebugUnitTest      # run unit tests
./gradlew lint detekt ktlintCheck  # static analysis
```
The debug APK is written to `app/build/outputs/apk/debug/`.

## Project structure
```
app/                 Application entry point and navigation
core-ui/             Ritmotu design system (Compose theme, tokens)
core-data/           Connection contract, storage
core-discovery/      Network discovery (mDNS / NSD)
core-protocol-atv/   Android TV / Google TV remote protocol
core-protocol-adb/   Fire TV control over ADB
feature-*/           Devices, remote and settings screens
build-logic/         Shared Gradle convention plugins
docs/                Product spec, architecture decisions, guidelines
```
Built with Kotlin, Jetpack Compose, Material 3, Hilt, Coroutines/Flow, Protocol Buffers (lite) and Tink.

## Contributing
Issues and pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR. To report a security issue, email **gvlandcompany@gmail.com** rather than opening a public issue.

## License
See [LICENSE](LICENSE). Third-party components are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Disclaimer
Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates.

---
<p align="center">© 2026 gvlandcompany · Hyderabad, India</p>

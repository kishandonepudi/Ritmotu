# Changelog

All notable changes to Ritmotu – TV Remote are recorded in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Unreleased

First stable release, versionCode 4. Notes and checklist: [docs/releases/1.0.0.md](docs/releases/1.0.0.md).

### Changed
- Pick a look on first launch: Colorful (the default) or Light. Both use dark-on-light or light-on-dark text that is easy to read, large type, and a border on every button and card. Change it any time in About.
- The remote fits the screen on phones and tablets, upright or sideways, with no scrolling. The key rows grow to fill the space.
- The TV list is now the home screen. Each TV shows its name, type, IP address and status, so two TVs with the same name can be told apart.
- Buttons stack instead of breaking words when the text size is large.
- The app icon now shows an R.

### Added
- Assistant key: opens the TV's assistant and search screen.
- Rename a saved TV, for example to "Bedroom TV".
- Forget asks before removing a TV.

### Fixed
- Typing on an Android TV now works before the TV opens its own keyboard: plain text goes as key presses until it does.
- Disabled buttons and the version number were pale grey on white and hard to read.

## [0.2.0]

### Added
- Find TVs on your Wi-Fi automatically, or enter a TV's IP address by hand (F1, F2).
- Pair with Android TV and Google TV devices using the code shown on the TV, then control them over an encrypted connection (F3).
- Control Fire TV devices over network ADB, with a guided setup that walks you through turning on ADB debugging (F4).
- Remote keys on the remote screen: D-pad, OK, Back, Home, Menu, volume, Mute, Power and media keys (F5).
- Touchpad: swipe to move around the TV menus and tap to select (F6).
- Type on your phone keyboard to send text to the TV (F7).
- Saved TVs: switch between TVs you've already connected to (F8).
- Ritmotu reconnects to the last TV you used when you open it.
- If a connection drops, the app reconnects on its own and waits a bit longer between each try.
- Forget a single TV, or use Clear all data to remove every saved TV with its keys and certificates (F11).
- The Fire TV (ADB) key is now stored encrypted with a key held in Android Keystore; keys from earlier builds are encrypted on first use, so you do not need to allow the phone again on the TV.
- Quick-settings Power tile for the last TV you used (F9).
- Home-screen widget with Power, volume, Mute and Home (F9).
- A clear message when a device isn't supported, for example Fire TV devices on Vega OS (F10).
- About screen with the app version, the publisher and the compatibility disclaimer.
- The privacy policy and open-source licences can be read inside the app.
- The remote remembers whether you last used the touchpad or the D-pad.

### Changed
- New look: Ritmotu is now part of the Freetia family, with the Freetia tile icon and a dark theme.
- If the very first connection to a TV fails, for example because of a mistyped IP address, the app shows the error and a Retry button instead of retrying on its own.

### Fixed
- Typing on an Android TV now works before the TV opens its own keyboard: plain text goes as key presses until it does.
- The client key is now created before the TLS handshake asks for it, so Android TV pairing no longer fails at that step.
- The widget and tile cap how many quick presses can wait in line, and they reuse the open connection.
- Cancelled touchpad gestures are ignored, so they no longer send a stray key.
- A device is shown as unsupported only when there is a clear sign that it is, not on a guess.
- The app asks you to pair again only when the TV actually rejects it, not after a short network drop.
- On small phones the version number no longer covers the bottom row of keys.

### Known limits
- Sending keys to Android TV and Google TV devices has not been tested on a real TV yet.
- On Fire TV, accented letters and emoji may not type.
- Fire TV connections are not encrypted. Use them only on a home network you trust.

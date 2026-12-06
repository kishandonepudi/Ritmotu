# Product & Technical Spec (v1.0)
Owners: PM (requirements) · CTO (architecture)

## Functional requirements
| ID | Requirement | Acceptance |
|---|---|---|
| F1 | Auto-discover TVs on the LAN | Devices listed ≤3 s via NSD |
| F2 | Manual IP entry | Connects with a valid IP; clear error otherwise |
| F3 | Android TV/Google TV pairing | 6-char code on TV → paired; cert stored |
| F4 | Fire TV via ADB | Guided setup; "Allow debugging" accepted → connected |
| F5 | Keys: D-pad, OK, Back, Home, Menu, Vol±, Mute, Power, Play/Pause, RW, FF | ≤80 ms p95 |
| F6 | Touchpad swipe → D-pad | Swipe + tap work |
| F7 | Keyboard text to TV | Text appears in the TV's search field |
| F8 | Saved devices, auto-reconnect | Last device reconnects on launch |
| F9 | Widget + quick-settings tile | Keys work without opening the app |
| F10 | Unsupported device message (Vega OS, etc.) | Clear message, no crash |
| F11 | Forget device / Clear all data (D-013) | Removes the device, its keys and certs; "Clear all" leaves no app data behind |

## Protocols
**Android TV Remote v2**: mDNS `_androidtvremote2._tcp`. Pairing is on TLS :6467 and control on TLS :6466, using a self-signed client cert (RSA-2048) kept in Keystore. Messages are varint-length-prefixed protobuf. Pairing secret = SHA-256(client mod+exp, server mod+exp, last 4 hex chars of the code); the first byte must match the code. Control flow: Configure → SetActive → KeyInject. Answer Ping to keep the connection alive, and use IME messages for text.
**Fire TV (Fire OS)**: ADB over TCP :5555, using the `dadb` library (Apache-2.0). The user must turn on Developer options → ADB debugging. Keep one shell stream open. **Only these commands are allowed:** `input keyevent <KEYCODE>`, `input text <escaped>`, `am start`/`monkey -p <pkg>`. Arbitrary shell is never allowed. mDNS `_amzn-wplay._tcp` may be used only to show the device name.
**Optional (v1.x)**: DIAL for launching apps, Wake-on-LAN.

## Architecture
Clean architecture, MVVM, Hilt, Coroutines/Flow.
Modules: `app`, `core-ui` (theme/tokens), `core-discovery`, `core-protocol-atv`, `core-protocol-adb`, `core-data` (DataStore + Android Keystore + Tink), `feature-devices`, `feature-remote`, `feature-settings`.
Shared interface: `TvConnection { connect(); send(key: RemoteKey); sendText(s); state: StateFlow }`.

## Permissions (no others without gate G3)
INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_MULTICAST_STATE, and the platform local-network permission when our targetSdk requires it (re-check at every SDK bump, and show a rationale screen first).

## Non-functional
Crash-free ≥99.5%, cold start ≤1.5 s, APK ≤15 MB, TalkBack labels on every control, 48dp touch targets, works offline (LAN only).

## Privacy engineering (D-010 to D-014)
- Backup: use `dataExtractionRules` and `fullBackupContent` to exclude the device DB, pairing certs and the ADB key from cloud backup and device transfer.
- Fire TV setup screen: "Fire TV connections aren't encrypted. Use only on a home network you trust."
- Purchases: the Play Billing Library acknowledges and verifies them on the device. No backend.
- No crash or analytics SDK in v1. Adding one later needs G2 + G3 + G5.

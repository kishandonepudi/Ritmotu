# ADR-0002: Fire TV control via network ADB (dadb)
**Status:** Accepted (G2 approved by CEO, 2026-12-06) · **Date:** 2026-12-06 · **Owner:** cto-architect

## Context
Fire TV (Fire OS 7/8) does not offer the Android TV Remote v2 service. The only documented local control path that needs no cloud and no Amazon SDK is ADB over TCP :5555, which the user turns on in Developer options. ADB gives full shell access, so a bug or misuse could do real harm to the user's device. Fire TV devices on **Vega OS** (non-Android) have no ADB.

## Decision
- **Transport:** ADB-over-TCP on :5555 through **dadb** (Apache-2.0, pure Kotlin, no adb binary). Pin the version in the catalog and list it in THIRD_PARTY_NOTICES.md.
- **Auth:** generate one RSA ADB key pair per install and store it in Keystore/EncryptedFile. The user approves it once on the TV ("Allow USB debugging", with "Always allow" checked).
- **Session:** keep one long-lived `shell:` stream per device and write commands to it, so we avoid paying a connection cost on every key. Every operation has a timeout, and the connection reconnects with backoff.
- **Command allow-list:** enforced in one class, `AdbCommandBuilder`. No API accepts a raw string.
  | Allowed | Construction |
  |---|---|
  | `input keyevent <KEYCODE>` | only from the `RemoteKey` → int keycode map |
  | `input text <escaped>` | text escaped by whitelist (`[A-Za-z0-9]`, space → `%s`, all other characters backslash-escaped). Max 500 chars. |
  | `monkey -p <pkg> 1` / `am start -n <pkg/activity>` | `pkg` must match `^[a-zA-Z][\w]*(\.[\w]+)+$` |
  Anything else, including `;`, `|`, `&&`, backticks, `$()` and newlines in arguments, is rejected. Unit tests cover these injection cases.
- **Discovery:** use NSD `_amzn-wplay._tcp` only to show the device name. The connection goes to the user-confirmed IP on :5555.
- **Vega OS / unsupported:** out of scope (CEO brief). If the device has no ADB response or the fingerprint is not Fire OS, show the F10 "not supported" message and do not retry.
- **Logging:** never log the ADB key, the command text from `input text`, or IP+MAC pairs.

## Consequences
- + Works on every Fire OS device with no Amazon SDK and no proprietary code.
- − **User friction:** setup takes 5 steps (Settings → My Fire TV → About → click 7× → Developer options → ADB debugging ON → accept the prompt on the TV). It needs a guided wizard with illustrations (Brand) and plain-text help (Docs). We expect setup drop-off and will track it locally only.
- − Developer options can be reset by Fire OS updates, so the app must detect that and send the user back to the wizard.
- − ADB is a powerful channel. The allow-list is a security boundary and any change to it needs a Security review.
- Legal: store-listing copy must explain why Developer options are needed and must not imply that Amazon endorses the app (G5).

## Addendum (CEO D-010, 2026-12-06)
ADB/TCP is cleartext. The setup flow must show the unencrypted-network warning from the product spec (Privacy engineering section), and the privacy policy and terms disclose it.

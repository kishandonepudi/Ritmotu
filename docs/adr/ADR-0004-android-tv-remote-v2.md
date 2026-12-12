# ADR-0004: Android TV Remote v2 protocol and `.proto` provenance
**Status:** Accepted for spikes (G2 via D-018, D-024); release blocked on ⚖️ counsel interop review · **Date:** 2026-12-06 · **Owner:** cto-architect

## Context
Google TV and Android TV devices expose the "Android TV Remote Service" v2 on the LAN (mDNS `_androidtvremote2._tcp`). There is no public Google spec. It is the only no-cloud, no-SDK path for F3/F5 on these TVs. Legal §2 allows only clean-room code from public open-source references (Apache-2.0, MIT, BSD) and our own testing.

## Decision
### Transport and ports
- **:6467 pairing**, **:6466 control**. Both use TLS 1.2+ with mutual auth (client cert required by the TV). Hostname verification is off because the peer is a self-signed cert on an IP, and the pin below replaces it.
- Module: `core-protocol-atv`, which implements `TvConnection` (ADR-0001).

### Client certificate (D-016)
- One **RSA-2048** key pair per install, generated in **AndroidKeyStore** (non-exportable, `PURPOSE_SIGN`, SHA-256 digest, PKCS#1 padding). The Keystore self-signed X.509 cert has CN=`ritmotu`, serial random, and 10-year validity.
- **Amendment (2026-12-12, security-engineer approved with conditions, all done):** the key also gets `PURPOSE_DECRYPT` with `ENCRYPTION_PADDING_NONE`, and the alias moves to `ritmotu_atv_client_v2`. Conscrypt does the RSA-PSS CertificateVerify (TLS 1.3, and TLS 1.2 when the TV prefers PSS) as a raw RSA private operation, which a sign-only Keystore key refuses, so no handshake could complete (found on the emulator TV). The key stays non-exportable; raw RSA gives no capability beyond the existing `DIGEST_NONE` + PKCS#1 signing. The alias is private to `ClientIdentity`, and `ClientIdentityAliasGuardTest` fails the build if the alias literal appears in any other main source file.
  The key is single-purpose (TLS client auth only) and must never encrypt or decrypt app data. The v1 key is deleted on first use of v2, and `ClientIdentityKeyTest` (instrumented) checks purposes, paddings and non-exportability.
- It is exposed to JSSE through a custom `X509KeyManager` that reads the alias from AndroidKeyStore. Fallback (only if the device Keystore cannot serve TLS client auth): a PKCS#8 key and cert encrypted with **Tink AEAD** (AES-256-GCM) under a Keystore-held master key, stored in app-private files. It is never written in plaintext and never backed up (`allowBackup` excludes it).
- Regenerating the cert invalidates all pairings, so every TV must be re-paired.

### Server-cert trust model (TOFU + pin)
- **Pairing (:6467):** the TrustManager accepts the TV's self-signed cert *for this handshake only* and captures it. That same cert is used in the secret hash, so a MITM cert yields a wrong hash and pairing fails.
- After `PairingSecretAck`, **pin SHA-256(SPKI)** of the server cert per device ID. Store it in DataStore, encrypted with Tink under the Keystore master key.
- **Control (:6466):** the TrustManager rejects any cert whose SPKI hash ≠ pin. On mismatch: `ConnectionState.RePairRequired`, no retry and **no silent re-pin**. The user must confirm re-pairing (a TV factory reset or OS update can rotate the cert).
- If the TV rejects our client cert (TLS alert / handshake failure after a valid pin), the result is also `RePairRequired`.

### Framing
- Every message = **protobuf base-128 varint length** + serialized message bytes, on both ports. The reader caps frames at 64 KiB (larger → protocol error, close). Partial reads are buffered, and one frame is parsed per message. Golden-byte tests cover lengths 0, 127, 128 and 300.

### Pairing flow (:6467)
Outer envelope: `protocol_version=2`, `status=200 (OK)`, one payload. Any non-OK status aborts.
1. → `PairingRequest{service_name, client_name="Ritmotu"}` ← `PairingRequestAck`
2. → `PairingOption{input_encodings=[HEXADECIMAL, symbol_length=6], preferred_role=INPUT}` ← `PairingOption`
3. → `PairingConfiguration{encoding=HEXADECIMAL/6, client_role=INPUT}` ← `PairingConfigurationAck`. The TV now shows the 6-hex-char code.
4. The user enters the code → → `PairingSecret{secret}` ← `PairingSecretAck`. Then pin and close.

### Pairing hash
`secret = SHA-256( client_modulus ‖ client_exponent ‖ server_modulus ‖ server_exponent ‖ hexToBytes(code[2..6]) )`
- Moduli and exponents are the unsigned big-endian magnitude bytes (strip the leading 0x00 sign byte from `BigInteger.toByteArray()`). This detail is confirmed by golden tests and the real-device spike (RIT-012).
- **First-byte check:** `secret[0]` must equal `hexToBytes(code[0..2])`. On mismatch, reject locally ("wrong code") and do not send. This saves a TV round trip and a lockout.
- The code and secret are never logged and are zeroed after use.

### Control flow (:6466), `RemoteMessage` oneof
- ← `RemoteConfigure` (TV) → `RemoteConfigure{code1=feature mask, device_info{model, vendor, package_name, app_version}}`
- ← `RemoteSetActive` → `RemoteSetActive{active=feature mask}`. The exact mask value is set from references and observation in RIT-013 (VERIFY).
- `RemoteStart{started}` from the TV marks the session ready, so `ConnectionState.Connected`.
- **Key:** → `RemoteKeyInject{key_code, direction=SHORT}`. A long press uses `START_LONG` … `END_LONG`. Only the `RemoteKey` → keycode map may build it. There is no per-key ack, so the latency (RIT-013) is measured as write-flush time plus the next Ping RTT, and documented as such.
- **Ping:** ← `RemotePingRequest{val1}` → `RemotePingResponse{val1}`, answered immediately on the reader coroutine.
- **IME (text):** ← `RemoteImeKeyInject` / `RemoteImeShowRequest` tells us a field is focused. → `RemoteImeBatchEdit{ime_counter, field_counter, edit_info[text]}` echoing the counters from the TV. Max 500 chars per send. Text is never logged.
- `RemoteError` → log the code only and close.
- Unknown fields and messages are ignored (forward compatibility).

### Timeouts
| Step | Timeout |
|---|---|
| TCP connect | 3 s |
| TLS handshake | 5 s |
| Each pairing request→response | 10 s |
| User code entry | 120 s, then cancel pairing |
| Configure→Start | 5 s |
| Idle watchdog (no Ping or other frame) | 15 s, then treat as dead and reconnect |
| Write flush | 2 s |

### Reconnect and backoff
- Exponential backoff 0.5 s → 1 → 2 → 4 → 8 → 16 → cap 30 s, with ±20% jitter. It resets after `RemoteStart`.
- Paused while there is no Wi-Fi (ConnectivityManager callback) and while the app is in the background with no active screen. An immediate retry follows network regain or app foreground.
- No retry on `RePairRequired` or on user disconnect.
- One connection per device. Key presses during a reconnect are dropped, not queued (stale keys are worse than missed ones), and the UI shows "Reconnecting".

### Logging and privacy
No IP, MAC, code, secret, cert bytes, pin or IME text in logs or analytics (D-010 to D-014). Device ID = a random UUID that we assign.

## `.proto` provenance (clean room)
- `atv_pairing.proto` and `atv_remote.proto` are **written by us**: our own file layout, comments and naming, with field numbers and types as needed for wire compatibility. **No text is copied** from any reference `.proto`, and no Google proprietary code, decompiled APK or Google TV app resource is used.
- Sources consulted (read-only, for wire facts). Each licence must be confirmed from the repo LICENSE file at a pinned commit, recorded in `docs/legal/atv-provenance.md` by Legal:
  | Reference | Language | Licence (believed) |
  |---|---|---|
  | `tronikos/androidtvremote2` (used by Home Assistant) | Python | Apache-2.0 (verified via GitHub API 2026-12-06) |
  | `louis49/androidtv-remote` | Node.js | MIT (verified 2026-12-06) |
  | Home Assistant `androidtv_remote` integration (docs and code) | Python | Apache-2.0 (verified 2026-12-06) |
  Any candidate whose licence is not Apache-2.0, MIT or BSD, or that cannot be confirmed, is **dropped**, and facts taken only from it must be re-derived from observation.
- **Own observation:** a decrypted-at-our-endpoint capture of our own client talking to our own test TVs, plus hex dumps from our golden tests. This is used to confirm every field we send.
- No reference code is linked into the app, so no runtime dependency is added. Protobuf runtime: `protobuf-kotlin-lite` / `protobuf-javalite` (BSD-3-Clause), to be added to the catalog and THIRD_PARTY_NOTICES in RIT-012.

## Legal
- ⚖️ **Blocker for RIT-012 code merge:** Legal confirms (a) the four reference licences above, and (b) that a hand-written schema matching field numbers for interoperability is acceptable under the clean-room rule (Legal §2).
- ⚖️ Non-blocking for the spike, blocking for release: counsel confirms interoperability use in launch markets (EU Software Directive Art. 6, US 17 U.S.C. §1201(f)) (Legal §2). This is human-only per D-018.
- ⚖️ Naming: UI copy says "Android TV" / "Google TV" nominatively only (Legal §1).

## Consequences
- + No cloud, no Google SDK, and low latency on a persistent TLS socket.
- − This is an undocumented protocol, so Google can change it. Mitigation: unknown-field tolerance, a version check on `protocol_version`, and a "not supported" state.
- − A cert rotation on the TV forces the user to re-pair (by design, for security).
- Tickets are unchanged: RIT-012 (pairing, ≤400 lines) and RIT-013 (control, ≤400 lines) implement this ADR. RIT-015 reviews the cert storage and pinning.

## Amendment: one session per TV (F9)
A TV may drop an older session when a second one opens with the same client certificate. The quick-settings tile and the home-screen widget therefore reuse the app's open session. `RemoteViewModel` publishes its connection to the `ActiveSession` holder while it is Connected and clears it otherwise. `QuickKeySender` sends through that connection when the TV matches, and opens its own short-lived session (closed after 5 s idle) only when the app has none. It never closes the shared session. A shared send right after a drop can report success for a key that never left; that is accepted.

## Amendment: unsupported devices (F10)
`NOT_SUPPORTED` is reported only on definite signals: a refused port (ECONNREFUSED) or bytes that are not this protocol. Resets, EOF, timeouts and non-pin TLS failures stay retryable or `TLS_FAILURE`, so a TV that worked before keeps reconnecting after a network blip. A pin mismatch always means re-pairing.

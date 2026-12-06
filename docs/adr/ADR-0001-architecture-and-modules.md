# ADR-0001: App architecture, modules and build tooling
**Status:** Accepted (G2 approved by CEO, 2026-12-06) · **Date:** 2026-12-06 · **Owner:** cto-architect

## Context
Ritmotu controls Android TV / Google TV (ATV Remote v2) and Fire TV (ADB) devices over the LAN only (CLAUDE.md §1, spec). The constraints are: minSdk 26, APK ≤15 MB, cold start ≤1.5 s, key latency ≤80 ms p95, and PRs of ≤400 lines. We need module boundaries that let android-engineer and protocol-engineer work in parallel and that keep protocol code testable without a device.

## Decision
- **Language/UI:** Kotlin (latest stable), Jetpack Compose and Material 3 with the Ritmotu theme. Single activity, Navigation-Compose.
- **Pattern:** clean architecture with MVVM. ViewModels expose `StateFlow<UiState>`, the domain layer is pure Kotlin, and Coroutines/Flow handle all I/O on `Dispatchers.IO` with explicit timeouts.
- **DI:** Hilt, with KSP for annotation processing (no kapt).
- **Modules** (from the spec; adding any other module needs a new ADR and G2):

| Module | Type | Owner | Depends on |
|---|---|---|---|
| `app` | application | android-engineer | all `feature-*`, `core-ui` |
| `core-ui` | android-lib | brand-ux-designer / android-engineer | — |
| `core-data` | android-lib | android-engineer | — |
| `core-discovery` | android-lib | protocol-engineer | `core-data` |
| `core-protocol-atv` | android-lib | protocol-engineer | `core-data` |
| `core-protocol-adb` | android-lib | protocol-engineer | `core-data` |
| `feature-devices` | android-lib | android-engineer | `core-ui`, `core-data`, `core-discovery` |
| `feature-remote` | android-lib | android-engineer | `core-ui`, `core-data` |
| `feature-settings` | android-lib | android-engineer | `core-ui`, `core-data` |

  Feature modules never depend on each other or directly on `core-protocol-*`. `app` binds the implementations through Hilt multibinding keyed by `TvPlatform`.
- **Shared contract** lives in `core-data`, package `com.ritmotu.core.data.connection`, so we avoid adding a module:
  ```kotlin
  interface TvConnection {
      val state: StateFlow<ConnectionState>   // Disconnected | Connecting | PairingRequired | Connected | Error(reason)
      suspend fun connect()
      suspend fun send(key: RemoteKey)
      suspend fun sendText(s: String)
      suspend fun disconnect()
  }
  enum class RemoteKey { UP, DOWN, LEFT, RIGHT, OK, BACK, HOME, MENU, VOL_UP, VOL_DOWN, MUTE, POWER, PLAY_PAUSE, REWIND, FAST_FORWARD }
  ```
  `RemoteKey` covers the F5 key list exactly. Each protocol module maps it to its own key codes.
- **Storage:** DataStore for preferences and saved devices. Pairing certs and keys go in Android Keystore, or are encrypted with Google Tink under a Keystore-held master key when Keystore cannot hold the format (D-016).
- **Serialization:** protobuf-lite (ATV v2). Its schema is our own `.proto`, written from public protocol documentation, with no copied proprietary code.
- **Build tooling:** Gradle Kotlin DSL; `gradle/libs.versions.toml` version catalog as the only place for versions; convention plugins in `build-logic/` (android-library, compose, hilt, quality); JDK 17 toolchain; ktlint (via `org.jlleitschuh.gradle.ktlint`) and detekt with zero warnings and a shared `config/detekt.yml`; Android Lint with `warningsAsErrors`; Gradle configuration cache on; R8 full mode on release.

## Consequences
- + Protocol modules can be unit- and golden-byte-tested on the JVM, and features stay protocol-agnostic.
- + Convention plugins keep each module's build file to roughly 10 lines, which keeps the skeleton PR small.
- − Placing `TvConnection` in `core-data` couples the protocol modules to the storage module. If that becomes a problem, splitting out `core-model` needs ADR + G2.
- − Hilt adds about 1 MB and some startup cost. Verify cold start ≤1.5 s in Phase 3.
- New SDKs (dadb: ADR-0002) and new protocols (ATV v2: ADR-0004, to be written before RIT-012) each need their own ADR.

## Addendum (CEO D-016, 2026-12-06)
Encrypted storage uses Android Keystore + Google Tink (Apache-2.0), not `androidx.security:security-crypto`.
Clarification (CTO, RIT-002 review, 2026-12-06): `app` may also depend on `core-data`, `core-discovery` and `core-protocol-*`, but only to wire Hilt bindings. It holds no protocol logic, and features still never depend on `core-protocol-*`.

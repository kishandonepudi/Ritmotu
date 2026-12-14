# CEO Brief — Ritmotu – TV Remote

**Status:** Approved v1.0 · **Owner:** CEO · **Date:** 2026-12-06

## 1. Vision
*One remote for every smart TV in the house, with no cloud, no account and no clutter.*

## 2. Mission
Give people a fast, private and beautiful phone remote that finds their Android TV, Google TV or Fire TV on the home Wi-Fi in seconds and simply works.

## 3. The problem
- Physical remotes get lost, run out of battery or break.
- The official phone remotes are tied to one brand, need an account, or bury the remote inside a bigger app.
- Many "universal remote" apps are full of ads, ask for too many permissions or trick users into thinking they are official.

## 4. Our answer — product pillars
| Pillar | Promise | Measurable target |
|---|---|---|
| **Instant** | Find the TV and connect fast | Discovery ≤ 3 s, key-press latency ≤ 80 ms p95 on LAN |
| **Universal** | Android TV, Google TV and Fire TV in one app | ≥ 95% pairing success on the certified device matrix |
| **Private** | Everything stays on the local network | Zero data collected by default (Play Data Safety: "No data collected") |
| **Honest** | No dark patterns, clearly unofficial | Zero store policy strikes |
| **Delightful** | A clean, branded UI with haptics | Play rating ≥ 4.5, crash-free sessions ≥ 99.5% |

## 5. Scope
### MVP (v1.0) — in scope
- Automatic discovery (mDNS/NSD) and manual IP entry
- Android TV / Google TV pairing and control (Remote v2 protocol)
- Fire TV control via network ADB, with a guided setup
- D-pad, OK, Back, Home, Menu, Volume ±, Mute, Power, Play/Pause, Rewind and Fast-forward
- Touchpad mode (swipe gestures that map to D-pad)
- Keyboard: send text to the TV's search fields
- Multiple saved devices, quick switching, last-device auto-reconnect
- Home-screen widget and quick-settings tile
- Light and dark themes, haptics, TalkBack support
- English at launch, with string resources ready for i18n

### v1.x — next
- App launcher shortcuts (DIAL / launch intents)
- Wake-on-LAN power on (where the TV supports it)
- Wear OS companion
- More languages: Hindi, Spanish, Portuguese (BR), German, French, Arabic (RTL)

### Out of scope (for now)
- IR blaster control, Roku, Samsung Tizen, LG webOS, Apple TV
- Fire TV devices on **Vega OS** (non-Android); show a clear "not supported" message
- Voice/microphone streaming (needs its own privacy review first)
- Any cloud features, accounts or remote access from outside the home network

## 6. Business model (CEO decision: freemium, no ads at launch)
- **Free:** every core remote feature, with no limit on devices.
- **Ritmotu Plus** (one-time in-app purchase through Google Play Billing): themes, custom button layouts, widgets with several devices, and app shortcuts.
- **No ads in v1.0.** If ads are ever considered, it needs a CEO and Legal review first, and ads are never shown on the remote screen itself.

## 7. Roadmap
| Phase | Weeks | Exit gate (human sign-off) |
|---|---|---|
| 0. Foundation | 1–2 | Repo, CI, brand assets, legal clearance of the name started |
| 1. Protocol spikes | 3–5 | Android TV pairing + key send and Fire TV ADB key send proven on real devices |
| 2. MVP build | 6–11 | Feature complete, internal test track |
| 3. Hardening | 12–14 | Device matrix pass, security review, accessibility audit |
| 4. Launch | 15–16 | Legal sign-off, store listing approved, staged rollout 10% → 100% |

## 8. KPIs reported weekly to the CEO
Pairing success rate (from the QA lab), crash-free rate, ANR rate, p95 latency, Play rating, D7 retention (from Play Console aggregates only), and open P0/P1 bugs.

## 9. CEO decision log
| # | Decision | Date |
|---|---|---|
| D-001 | Local-only architecture; no backend in v1 | 2026-12-06 |
| D-002 | Kotlin + Compose; no cross-platform framework | 2026-12-06 |
| D-003 | Fire TV through network ADB, the documented developer path | 2026-12-06 |
| D-004 | Freemium, one-time IAP, no ads in v1 | 2026-12-06 |
| D-005 | AI agents do the work; humans own every release, legal and brand gate | 2026-12-06 |
| D-006 | ADR-0001/0002/0003 accepted (G2) | 2026-12-06 |
| D-007 | Private GitHub repo in a company-owned org + GitHub Actions | 2026-12-06 |
| D-008 | Phase 1 devices: 1 Google TV, 1 Android TV, 1 Fire TV (Fire OS 7/8, no Vega OS) | 2026-12-06 |
| D-009 | Trademark: knockout → full search → file IN, US, EU (cl. 9, 42) + Play name check | 2026-12-06 |
| D-010 | Fire TV ADB traffic is not encrypted: disclose it in the policy and terms, and show a one-line warning in the Fire TV setup screen | 2026-12-06 |
| D-011 | Exclude pairing keys and saved devices from Android Auto Backup | 2026-12-06 |
| D-012 | Play Billing purchases are verified on the device only; no server (in line with D-001) | 2026-12-06 |
| D-013 | Scope addition (G1): F11 "Forget device / Clear all data" | 2026-12-06 |
| D-014 | No crash or analytics SDK in v1; use Play Console vitals only. Data Safety form uses Variant A | 2026-12-06 |
| D-015 | License exception: official Google Play SDKs (Billing only) allowed despite being closed source | 2026-12-06 |
| D-016 | Drop androidx security-crypto; use Android Keystore + Google Tink (Apache-2.0) for encrypted storage. Amend ADR-0001 | 2026-12-06 |
| D-017 | applicationId = `com.ritmotu.tvremote` (permanent; no domain needed; Kotlin namespace stays `com.ritmotu.*`). Register a matching domain after trademark clearance | 2026-12-06 |
| D-018 | CEO pre-approves all planned phases (G1 within roadmap, G2/G4 for routine items); Claude decides safe calls and logs them here. Still human-only: push/publish, G6 merge on GitHub, G7 release, signing, counsel, license choice, brand identity changes | 2026-12-06 |
| D-019 | Build step must also compile test sources (`assembleDebugAndroidTest`). Instrumented tests run on a phone AVD (TV AVD optional) | 2026-12-06 |
| D-020 | Token economy is mandatory for all agents and coordinator (see CLAUDE.md 8b and each agent file) | 2026-12-06 |
| D-021 | CI: gate job may use `checks: read`; reports as artifacts (no GHAS); RIT-003 318 lines accepted | 2026-12-06 |
| D-022 | Accessibility: add text-only ink tokens (coralInk/tealInk/errorInk) for the light theme; brand fill colors are unchanged | 2026-12-06 |
| D-023 | Brand fonts (Plus Jakarta Sans, Inter, OFL) move to follow-up RIT-018; system sans until then. Play icon 512 PNG rendered from the SVG | 2026-12-06 |
| D-024 | ADR-0004 accepted for Phase 1 spikes; reference licences verified (polo-java dropped); counsel interop review is a release blocker, not a spike blocker | 2026-12-06 |
| D-025 | Mandatory pre-release cleanup of build outputs and Claude temp files (scripts/cleanup.ps1) before every release | 2026-12-06 |
| D-026 | RIT-010 202 + RIT-011 415 lines accepted (growth from review fixes); FakeTvConnection moves to testFixtures when features need it; Fire TV name = raw serviceName for now; CHANGE_WIFI_MULTICAST_STATE covered by spec approval (G3) | 2026-12-06 |
| D-027 | RIT-012 owns adding protobuf + Tink to the catalog; RIT-014 adds dadb only and keeps the ADB key in backup-excluded files/adb, Tink-wrapped in a follow-up after RIT-012 lands | 2026-12-06 |
| D-028 | Laptop ran out of memory during parallel builds: only one Gradle build at a time; the emulator runs only for tests; JVM crash dumps are gitignored and removed by cleanup.ps1 | 2026-12-06 |
| D-029 | Commit hygiene: no AI co-author or tool-attribution trailers; history rewritten before the first push | 2026-12-06 |
| D-030 | RIT-012 ~630 lines approved for the spike; RSA-PSS and SharedPreferences pin store (backup-excluded) accepted; ksp.incremental=false after repeated snapshot corruption | 2026-12-06 |
| D-031 | CLAUDE.md and .claude/ are local-only (gitignored, purged from unpushed history) | 2026-12-06 |
| D-032 | RIT-014: 435 lines approved for the spike; rejecting control chars (stricter than ADR-0002) accepted; launch via monkey only for now; an unaccepted ADB prompt must surface as an authorization-needed error, not a timeout | 2026-12-06 |
| D-033 | Phase 2 fixes approved by the human owner: 7c331ef (617 lines) and 81d027d (698 lines) size exceptions; G3 for INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE, CHANGE_WIFI_MULTICAST_STATE (spec list); G6 for merging feat/phase2-remote into main (2a22cbd); client key fix 958e67c (DECRYPT + no padding, single purpose) | 2026-12-12 |
| D-034 | Ritmotu becomes a Freetia sub-brand (approved by the human owner): Freetia tile and Guide F mark, Freetia colour tokens, dark only, system sans, "by Freetia" publisher line. Supersedes the coral R identity in D-022 and D-023. Store art re-render (G4), class 42 clearance (counsel) and G5 legal sign-off remain open. CTO size exception for the 495-line code rebrand. | 2026-12-12 |
| D-035 | Commits, PR text and code comments must read as written by a careful human engineer: plain words, the why not the what, no AI phrasing or filler (CLAUDE.md 9b). Requested by the human owner. | 2026-12-12 |
| D-036 | Light, senior-friendly design, asked for by the human owner: light theme only, text 7:1 or better, body 18 sp or more, every button with a 2 dp border, 64 dp tall and a text label, checked by a contrast unit test ("no white on white"). Freetia tile and blue/violet hues stay; deeper blue/violet tones carry text. Supersedes the dark-only part of D-034. | 2026-12-13 |
| D-037 | Owner decision: the Ritmotu tile carries a white "R" glyph instead of the Freetia "Guide F". Tile shape and gradient stay Freetia. Launcher, in-app mark, logo SVG and store art follow. | 2026-12-13 |
| D-038 | Owner decision: two looks, picked on first launch and changeable in About. Colorful (indigo with amber, lilac and mint) is the default; Light is the D-036 palette. Both are held to 7:1 text by the contrast test. Remote and Home fit the screen without scrolling; only the TV list scrolls when long. Supersedes the light-only part of D-036. | 2026-12-14 |
| D-039 | Owner decision: every release ships with release notes in `docs/releases/<versionName>.md`, written before the signed build and linked from the CHANGELOG. Rule 11 in CLAUDE.md. | 2026-12-14 |
| D-040 | Owner decision: all on-device work (instrumented tests, installs, screenshots, manual checks) runs on the physical device connected over USB ADB. Agents never create or boot an emulator/AVD; with no device connected they stop and ask. Rule 12 in CLAUDE.md. Supersedes the AVD part of D-019 and the emulator part of D-028 for local work (CI emulator jobs in ADR-0003 are unchanged). | 2026-12-14 |

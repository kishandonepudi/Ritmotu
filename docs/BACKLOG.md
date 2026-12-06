# Backlog: Phase 0 (Foundation) and Phase 1 (Protocol spikes)
Owner: cto-architect (breakdown) · product-manager (priority) · Scope source: 00-CEO-BRIEF §7, 02-PRODUCT-SPEC · ADRs: docs/adr/

## Phase 0 kickoff (weeks 1–2)
**Start these 3 in parallel now** (they have no dependencies):
1. **RIT-001** Git repo and branch rules (release-devops). This unblocks all code.
2. **RIT-008** Trademark clearance request for "Ritmotu" (legal-compliance + human counsel). It has the longest lead time and is on the exit gate.
3. **RIT-007** Privacy policy draft (legal-compliance).

Next, once RIT-001 merges: RIT-002, then RIT-003, RIT-004 and RIT-005 in parallel. RIT-006 can start at any time.
**Phase 0 exit gate (CEO):** RIT-001…RIT-005 merged, CI green, and RIT-008 filed with counsel.
**Before Phase 1 code:** a human signs off ADR-0001…0003 (G2).

### CEO questions
1. **Repo hosting:** where should the repo live? *Recommendation:* a private GitHub repo under a company-owned org (not a personal account), with GitHub Actions. ADR-0003 assumes this.
2. **Test devices for Phase 1 (budget):** *Recommendation:* buy 1 Google TV (Chromecast with Google TV or Google TV Streamer), 1 Android TV device, and 1 Fire TV on Fire OS 7/8 (e.g. Fire TV Stick 4K, 2nd gen / 4K Max). Avoid Vega OS models such as the Fire TV Stick 4K Select. We will grow this to the full 7-device matrix in Phase 3.
3. **Trademark jurisdictions:** *Recommendation:* run knockout and full searches, then file in India, the US (USPTO) and the EU (EUIPO), classes 9 and 42. Run the Play Store name-collision check at the same time.

---

## Phase 0: Foundation

| ID | Title | Owner | Depends | Human gate |
|---|---|---|---|---|
| RIT-001 | Git repo and branch rules | release-devops | — | Human creates the org/repo; G6 rules set by a human admin |
| RIT-002 | Gradle multi-module skeleton | android-engineer | RIT-001, ADR-0001 (G2) | G2, G6 |
| RIT-003 | CI workflows | release-devops | RIT-002, ADR-0003 (G2) | G6 |
| RIT-004 | Compose theme from brand tokens | brand-ux-designer | RIT-002 | G4 (visual check) |
| RIT-005 | App icon from ritmotu-logo.svg | brand-ux-designer | RIT-002 | G4 |
| RIT-006 | THIRD_PARTY_NOTICES.md | legal-compliance | — | G5 |
| RIT-007 | Privacy policy draft | legal-compliance | — | G5 (+ counsel) |
| RIT-008 | Trademark clearance request | legal-compliance → human counsel | — | G4 + G5, outside counsel |
| RIT-017 | detekt 2.x migration (follow-up to RIT-002) | cto-architect | RIT-002, stable detekt 2.x | G6 |
| RIT-018 | Bundle brand fonts (OFL) + OFL.txt, replace TODO(RIT-004) | brand-ux-designer | RIT-004 | G4 |

**RIT-001: Git repo and branch rules** (≤150 lines)
- AC: `main` is protected exactly as in ADR-0003 (PR required, 1 human approval, stale approvals dismissed, no force-push or bypass). `.gitignore` excludes `*.jks`, `*.keystore`, `local.properties` and `.env`. Added: `.github/pull_request_template.md` (Standards template), `CODEOWNERS`, `CONTRIBUTING.md` (branch names `feat|fix|chore/RIT-nnn-*`, Conventional Commits), and `LICENSE` placeholder that only a human may fill (CLAUDE.md §10). Existing docs are committed.

**RIT-002: Gradle multi-module skeleton** (≤400 lines)
- AC: the 9 modules from ADR-0001 plus `build-logic` convention plugins and `gradle/libs.versions.toml`. Hilt + KSP. minSdk 26 and targetSdk = the current Play requirement. JDK 17 toolchain. ktlint, detekt (`config/detekt.yml`), Android Lint `warningsAsErrors` and Kover are configured. An empty single-activity `app` launches. `./gradlew assembleDebug lint detekt ktlintCheck` is green. No feature code. The manifest contains only spec permissions (none needed yet).

**RIT-003: CI workflows** (≤300 lines)
- AC: `build.yml`, `test.yml` (review-gated, with head-SHA checks) and `release.yml` skeleton per ADR-0003. Actions pinned to SHAs, least-privilege `permissions`, gitleaks, Dependabot. Required checks `build` and `tests` are registered on `main`. Proof: a demo PR shows that `tests` does not run before approval, and that a push after approval resets it. No secrets are added yet (release secrets are entered by a human later).

**RIT-004: Compose theme from brand tokens** (≤350 lines, in `core-ui`)
- AC: `RitmotuTheme` with light/dark `ColorScheme` built only from the 6 tokens in 03-BRAND-GUIDELINES, typography with bundled Plus Jakarta Sans + Inter (OFL license files included), and shapes/spacing tokens. Contrast ≥4.5:1 for text pairs. Screenshot or Compose preview tests for light and dark. No hard-coded hex values outside `core-ui`.

**RIT-005: App icon from `assets/brand/ritmotu-logo.svg`** (≤200 lines, mostly generated vector XML)
- AC: adaptive icon (foreground vector, background `ritmotu.midnight` or `ritmotu.cloud` as Brand decides), monochrome layer for themed icons (API 33+), round icon, and a 512×512 Play icon PNG exported to `assets/brand/`. No third-party marks. The SVG source is unchanged. A human signs off the rendered icon (G4). Delete the `MissingApplicationIcon` suppression in `config/lint.xml`.

**RIT-006: THIRD_PARTY_NOTICES.md** (≤150 lines)
- AC: lists every dependency in the catalog and the fonts, each with its license (Apache-2.0, MIT, BSD or OFL only) and copyright line. Includes dadb (Apache-2.0) ahead of Phase 1. Documents how it is updated (license report via Gradle on each catalog change). Any non-approved license is flagged to the CTO.

**RIT-007: Privacy policy draft** (≤200 lines, `docs/legal/privacy-policy.md`)
- AC: says that no data leaves the device, lists what is stored locally (saved devices, pairing certs, ADB key) and how to delete it, and explains each permission from the spec. No analytics in v1, or opt-in only if it is ever added. Includes a contact address placeholder. Gives a draft for the Data Safety form answers. Marked DRAFT until G5 + counsel.

**RIT-008: Trademark clearance request** (document ≤100 lines, then human action)
- AC: a brief for counsel covering the mark "Ritmotu" / "Ritmotu – TV Remote", the logo SVG, classes 9/42, target jurisdictions (CEO Q3), and a list of known similar marks found in a Play Store/web knockout. Sent to counsel by a human, with the date logged. Phase 0 exit needs it to be "started" only; the result gates launch (Phase 4).

---

## Phase 1: Protocol spikes (weeks 3–5)
Spike rule: production-quality interfaces, minimal UI (one debug screen in `app` behind `BuildConfig.DEBUG`). Every spike passes build → review → fix → build → test, and then a **real-device check by qa-engineer**.

| ID | Title | Owner | Depends | Human gate |
|---|---|---|---|---|
| RIT-009 | ADR-0004: Android TV Remote v2 protocol and `.proto` provenance | cto-architect | ADR-0001 | G2; Legal consult on schema provenance |
| RIT-010 | `TvConnection` / `RemoteKey` contract in `core-data` | protocol-engineer | RIT-002 | G6 |
| RIT-011 | NSD discovery spike | protocol-engineer | RIT-002 | G6 |
| RIT-012 | ATV v2 pairing spike | protocol-engineer | RIT-009, RIT-010 | G2 (via ADR-0004), G6 |
| RIT-013 | ATV v2 control + key-send spike | protocol-engineer | RIT-012 | G6 |
| RIT-014 | Fire TV ADB key-send spike (dadb) | protocol-engineer | RIT-010, ADR-0002 (G2) | G2, G6 |
| RIT-015 | Spike security review | security-engineer | RIT-012, RIT-014 | Security human sign-off |
| RIT-016 | Real-device verification and Phase 1 report | qa-engineer | RIT-011, RIT-013, RIT-014 | CEO Phase 1 exit gate |

**RIT-009: ADR-0004** (doc). AC: covers message flow, ports, cert model and pinning, the pairing-secret formula and the Ping/keep-alive. States that the `.proto` is written by us from public documentation and lists its sources with their licenses. Legal is consulted.

**RIT-010: Contract** (≤150 lines). AC: `TvConnection`, `ConnectionState`, `RemoteKey` (exactly the F5 keys) and `TvPlatform` as in ADR-0001, with KDoc. A fake implementation for tests. Unit tests.

**RIT-011: NSD discovery spike** (≤350 lines, `core-discovery`). AC: `Flow<List<DiscoveredTv>>` for `_androidtvremote2._tcp` and `_amzn-wplay._tcp`, with a multicast lock held only while scanning, a timeout, and deduplication by host. Unit tests with a fake NsdManager. **Real device:** the Google TV and the Fire TV are both listed ≤3 s on the test Wi-Fi (F1). IPs are not logged.

**RIT-012: ATV v2 pairing spike** (≤400 lines, `core-protocol-atv`). AC: generates an RSA-2048 self-signed client cert in Keystore. Pairing over TLS :6467 with a varint-prefixed protobuf. Computes the secret per spec, and the first-byte check rejects a wrong code. Pins the server cert after pairing. **Golden-byte tests** for framing and the secret hash. **Real device:** the 6-char code shown on the Google TV pairs, and the cert persists after an app restart (F3).

**RIT-013: ATV v2 control + key send** (≤400 lines). AC: TLS :6466 with the pinned cert, Configure → SetActive → KeyInject, Ping answered, and reconnect with backoff. All F5 keys are mapped. Golden-byte tests. **Real device:** every F5 key works on the Google TV and the Android TV, and the p95 send→ack latency logged by the debug screen is ≤80 ms over 100 presses.

**RIT-014: Fire TV ADB key send** (≤400 lines, `core-protocol-adb`). AC: dadb is added to the catalog and THIRD_PARTY_NOTICES. ADB key in Keystore + Tink (D-016). One persistent shell stream. `AdbCommandBuilder` enforces the ADR-0002 allow-list, with unit tests that cover injection strings. Non-ADB devices get the F10 "not supported" message. **Real device:** after "Allow debugging" on Fire OS 7 or 8, every F5 key works with p95 ≤80 ms over 100 presses (F4/F5).

**RIT-015: Spike security review** (review only). AC: checks key/cert storage, TLS pinning, no secrets/PIN/IP/text in logs, and that the ADB allow-list cannot be bypassed. Findings are filed as tickets. Done after QA per the pipeline order.

**RIT-016: Real-device verification** (test report ≤100 lines). AC: device models and OS versions recorded, and F1/F3/F4/F5 pass/fail with latency numbers. Failures go back to the owning ticket's fix step. The report goes to the CEO for the Phase 1 exit gate.

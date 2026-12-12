# Google Play Pre-Submission Checklist · Ritmotu v0.2.0

> **DRAFT.** Owner: `legal-compliance`. Needs gate G5 (Legal owner) before submission. Items marked ⚖️ need counsel. Re-check every answer against the live Play Console wording at submission time.
> Checked against the code on branch `release/0.2.0`, 2026-12-12 (manifest, `app/src/main/kotlin`, `res/xml` backup rules, Gradle deps).

## 1. Release blockers (must be closed before submission)
| # | Item | Found in code / docs | Owner |
|---|---|---|---|
| B1 | **Privacy policy link inside the app.** Play User Data policy asks for a policy link or text in the app as well as in Play Console. No link exists in v0.2.0. | No "privacy" string in `app/src/main` | Product + CTO |
| B2 | **About screen with "by Freetia", version and the Legal §1 disclaimer (verbatim).** Required by Legal guidelines §1. No About screen and no disclaimer text in the app. | No "affiliated" / "by Freetia" string in `src/main` | Product + Brand |
| B3 | **In-app "Open-source licenses" screen** (Legal guidelines, licensing). Not present. Apache-2.0 deps (Tink, dadb, protobuf, AndroidX) need their notices shown. | No license screen in `src/main` | CTO |
| B4 | **Android TV / Google TV compatibility claim.** CHANGELOG says key sending is not tested on a real TV. Listing line "Works with Android TV, Google TV and Fire TV devices" may go live only after QA verifies on a real device; otherwise remove "Android TV, Google TV" from the listing before submission. | `CHANGELOG.md` known limit; `docs/store/LISTING.md` | QA + docs-growth |
| B5 | Public privacy policy hosted at a public URL and entered in Play Console; ⚖️ items in `privacy-policy.md` resolved by counsel. | `[PRIVACY POLICY URL]` placeholder | Legal owner (human) |

## 2. Permissions and declarations
| Item | Answer for v0.2.0 | Note |
|---|---|---|
| Declared permissions | `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE` (all normal, install-time) | Matches the spec list. No runtime prompt. |
| Permissions Declaration Form (sensitive/restricted permissions) | **Not needed** | No SMS, Call Log, location, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`, exact alarm or similar. |
| `NEARBY_WIFI_DEVICES` | **Not declared, not needed** | NSD/mDNS discovery and TCP to a LAN IP do not need it (it covers Wi-Fi Aware / Wi-Fi Direct / scan APIs). Do not add it without an ADR (CLAUDE.md §2.5). |
| Local network permission (Android 17, apps targeting API 37) | **Not applicable yet** (`targetSdk = 36`) | Manifest comment records this. Before the bump to 37: ADR, rationale screen, policy §3 update, security + legal sign-off. ⚖️ none. |
| Accessibility API (`AccessibilityService`) | **Not used** | No accessibility service in the manifest; no IsAccessibilityTool declaration. |
| Foreground service types | **None** | No `<service>` with `foregroundServiceType`; no FGS declaration. |
| `BIND_QUICK_SETTINGS_TILE` | Protects our tile service; it is not a permission we request | Tile uses `unlockAndRun` when the phone is locked. |
| Exported components | `MainActivity` (launcher), `QuickKeysWidget` (launcher host), `PowerTileService` (system-bound) | `QuickKeyReceiver` is not exported. |
| Target API level | 36 | ⚖️ none; confirm it meets the Play target-API requirement in force on the submission date. |
| Advertising ID | Not used; declare "No" | No ads or analytics SDK; do not add `AD_ID` permission. |

## 3. Policy areas
| Policy | Status | Note |
|---|---|---|
| Families / Designed for Families | **N/A** | Target audience 13+ (or 18+); no under-13 age groups. ⚖️ Counsel to choose the age band (see data-safety-form.md). |
| Data safety | Variant A, no data collected | See [data-safety-form.md](data-safety-form.md). ⚖️ "collection" definition for LAN-only traffic. |
| Device and Network Abuse | Compliant in design | Controls only the user's own TV. Fire TV needs the user to turn on ADB debugging and tap "Allow" on the TV; the app shows a no-encryption warning. Explain this in reviewer notes. ⚖️ Counsel to confirm the ADB use description. |
| Impersonation / intellectual property | Compliant if B2 is closed | Freetia tile and colors only; third-party names in plain text for compatibility (Legal §1, Brand guide). Screenshots must not show third-party logos or TV home screens with logos (Brand guide). |
| Misleading claims / metadata | See B4 | No claims for voice, Wake-on-LAN, DIAL, "every TV" or pricing. |
| Payments | N/A for v0.2.0 | No Play Billing in the build. Declare "no in-app purchases". |
| Ads | No ads | CEO D-004. |
| Deceptive behavior (widget, tile) | Compliant | Widget and tile do only what their labels say (send keys to the connected TV). |
| Export compliance (encryption) | Standard TLS only | ⚖️ Counsel to confirm the export answer (Legal §5). |

## 4. Content rating questionnaire (IARC) – prep answers
| Question area | Answer |
|---|---|
| Category | Utility, Productivity, Communication or Other |
| Violence, fear, sexuality, nudity, crude humor, profanity | No |
| Controlled substances (drugs, alcohol, tobacco) | No |
| Gambling or simulated gambling | No |
| Users can interact or exchange content with other users | No |
| Shares the user's current physical location with others | No |
| Allows users to buy digital goods | No (v0.2.0) |
| Unrestricted internet access (for example a web browser) | No |
| Expected result | Lowest rating in every region (for example ESRB Everyone, PEGI 3). The final rating is issued by IARC. |

## 5. App access and reviewer notes
- All functions are available without login. A TV on the same Wi-Fi is needed to use control.
- Reviewer notes: explain discovery, the Android TV pairing code, Fire TV ADB setup ("Allow debugging?"), the no-encryption warning, and that no data leaves the LAN. Attach a short demo video link. [VIDEO LINK – docs-growth]

## 6. Human-only steps (charter §6; agents cannot do these)
- Legal owner G5 sign-off on this file, data-safety-form.md, privacy-policy.md and LISTING.md.
- Brand G4 sign-off on the listing and screenshots.
- Publishing the privacy policy URL; entering the Data safety, content rating and target-audience answers in Play Console.
- Signing the release and publishing to Play.

## Sign-off
| Role | Name | Date |
|---|---|---|
| Legal owner (G5) | | |
| Outside counsel (⚖️ items) | | |

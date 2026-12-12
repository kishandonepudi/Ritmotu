# Google Play Data Safety Form · Draft Answers

> **DRAFT.** Ticket RIT-007. Needs gate G5 (Legal owner) before it is entered in Play Console, and must match [privacy-policy.md](privacy-policy.md). Items marked ⚖️ need counsel. Re-check against the live Play Console questions at submission time, because Google changes the form wording.
> Basis: docs/02-PRODUCT-SPEC.md (v1.0), docs/00-CEO-BRIEF.md §6 (freemium, one-time IAP, no ads), docs/04-LEGAL-GUIDELINES.md §3.

## Variant
**Variant A – No data collected** is the final form for v1.0 (CEO D-014: no crash or analytics SDK in v1; Play Console vitals only).
Any new SDK, server or network endpoint (for example a crash reporter, which needs G2 + G3 + G5 per the spec) means this file, the form and the privacy policy must be updated **before** that build is promoted.

## Facts the answers rely on (engineering confirms in the release build before submission)
1. No server run by us or a third party receives remote-control data, device lists, keystrokes, text or IPs (CLAUDE.md §2.1). Owner: CTO.
2. **v0.2.0 has no Play Billing Library and no in-app purchases** (verified in `app/build.gradle.kts` and module deps, 2026-12-12). When Ritmotu Plus ships, purchases are verified on the device only; there is no app backend (CEO D-012), and this form must be re-checked. Owner: CTO.
3. No ads, crash or analytics SDK, and no Firebase / Google Analytics (CEO D-014). Verified 2026-12-12: runtime deps are AndroidX/Compose, Hilt, coroutines, protobuf-javalite, Tink, dadb; no `Log.*` calls in `src/main`. Owner: CTO. Verify against `THIRD_PARTY_NOTICES.md` and the license report.
4. `data_extraction_rules.xml` and `backup_rules.xml` exclude **all** sharedprefs, databases, `files/datastore`, `files/pairing` and `files/adb` from cloud backup and device transfer (CEO D-011). This covers the saved-TV list (`ritmotu_saved_tvs`), the Tink-encrypted ATV pins, the touchpad preference (`ritmotu_ui`) and the ADB key. Verified 2026-12-12. Owner: CTO + Security.
5. Commands, touchpad moves and typed text go only from the phone to the user's own TV on the local network; typed text is held in memory only (not saved, not logged). During Android TV pairing the app sends the phone model, manufacturer and app version to the TV. Fire TV (ADB) traffic on the LAN is unencrypted; disclosed in policy §2 and on the Fire TV setup screen (CEO D-010).
6. In-app "Forget" (per saved TV) and "Clear all data" exist in the Find TV dialog (F11, CEO D-013). Clear all data calls `ActivityManager.clearApplicationUserData()`.
7. Quick Settings tile and home-screen widget only reuse the in-app session to send keys; they store no data. The tile asks for unlock on a locked phone (`unlockAndRun`).
8. Closed (RIT-014b): the ADB private key is sealed with Tink AES-256-GCM under an Android Keystore master key in `files/adb` (D-016); plain keys from earlier builds are sealed and deleted on first use. Policy §2 and §10 now say the key is stored encrypted. Not a Data-safety "collection" item. Owner: Security.

## Variant A – answers
| Form question | Answer | Note |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | Data stays on the device or goes only to the user's own TV on the LAN. ⚖️ Counsel to confirm that sending keystrokes/text to the user's own TV on the local network is not "collection" under Google's definition (data transmitted off the device). |
| Is all of the user data collected by your app encrypted in transit? | Not shown / not applicable | The form skips this when the answer above is No. |
| Do you provide a way for users to request that their data is deleted? | Not shown / not applicable | Local deletion (in-app Forget device / Clear all data, F11) is documented in policy §7. |
| Account creation / account deletion URL | Not applicable | The app has no accounts. |
| Privacy policy URL | [PRIVACY POLICY URL] | ⚖️ Must be public and match privacy-policy.md. |
| Data types: Device or other IDs, App activity, App info and performance, Messages, Location, Personal info, Financial info | None collected or shared | Saved TV names/IPs, keys and the touchpad setting stay on the device (not collected). Phone model/maker sent to the user's own TV during pairing is not sent to the developer or a third party. ⚖️ Same counsel question as above. |
| Play Billing Library | Not in v0.2.0 | For the Plus release: ⚖️ Verify against Google's current published data-disclosure guidance for the Play Billing Library. If Google says it must be declared, add the data types it lists (likely under "Financial info → Purchase history"). |

## Related Play Console declarations (not part of the Data Safety form, listed so they stay consistent)
| Item | Draft answer | Note |
|---|---|---|
| Ads | "No, my app does not contain ads" | CEO decision D-004. |
| In-app purchases (store listing) | No, for v0.2.0 | No Play Billing in this build. Change when Plus ships. |
| Content rating, permissions, Families, accessibility | See [play-submission-checklist.md](play-submission-checklist.md) | – |
| Target audience | 13 and over [or 18 and over] | Not directed at children. ⚖️ Counsel to choose; do not include under-13 groups (Families policy). |
| App access | All functions available without login; a TV on the same network is needed to test control | Provide reviewer notes. |
| Export / encryption | Uses standard TLS only (mass-market encryption) | Per legal guidelines §5; answer accurately. ⚖️ |
| News / health / financial features / government | No | – |

## Sign-off
| Role | Name | Date | Variant |
|---|---|---|---|
| Legal owner (G5) | | | |
| Outside counsel (⚖️ items) | | | |

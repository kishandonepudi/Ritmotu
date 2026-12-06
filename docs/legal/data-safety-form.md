# Google Play Data Safety Form · Draft Answers

> **DRAFT.** Ticket RIT-007. Needs gate G5 (Legal owner) before it is entered in Play Console, and must match [privacy-policy.md](privacy-policy.md). Items marked ⚖️ need counsel. Re-check against the live Play Console questions at submission time, because Google changes the form wording.
> Basis: docs/02-PRODUCT-SPEC.md (v1.0), docs/00-CEO-BRIEF.md §6 (freemium, one-time IAP, no ads), docs/04-LEGAL-GUIDELINES.md §3.

## Variant
**Variant A – No data collected** is the final form for v1.0 (CEO D-014: no crash or analytics SDK in v1; Play Console vitals only).
Any new SDK, server or network endpoint (for example a crash reporter, which needs G2 + G3 + G5 per the spec) means this file, the form and the privacy policy must be updated **before** that build is promoted.

## Facts the answers rely on (engineering confirms in the release build before submission)
1. No server run by us or a third party receives remote-control data, device lists, keystrokes, text or IPs (CLAUDE.md §2.1). Owner: CTO.
2. Ritmotu Plus purchases are acknowledged and verified on the device through the Play Billing Library only; there is no app backend (CEO D-012). Owner: CTO.
3. No ads, crash or analytics SDK, and no Firebase / Google Analytics, in the v1.0 build (CEO D-014). Owner: CTO. Verify against `THIRD_PARTY_NOTICES.md` and the license report.
4. `dataExtractionRules` / `fullBackupContent` exclude the device DB, pairing certs and the ADB key from cloud backup and device transfer (CEO D-011). Owner: CTO + Security.
5. Commands and typed text go only from the phone to the user's own TV on the local network. Fire TV (ADB) traffic on the LAN is unencrypted; this is disclosed in policy §2 and on the Fire TV setup screen (CEO D-010).
6. In-app "Forget device" and "Clear all data" exist (F11, CEO D-013).

## Variant A – answers
| Form question | Answer | Note |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | Data stays on the device or goes only to the user's own TV on the LAN. ⚖️ Counsel to confirm that sending keystrokes/text to the user's own TV on the local network is not "collection" under Google's definition (data transmitted off the device). |
| Is all of the user data collected by your app encrypted in transit? | Not shown / not applicable | The form skips this when the answer above is No. |
| Do you provide a way for users to request that their data is deleted? | Not shown / not applicable | Local deletion (in-app Forget device / Clear all data, F11) is documented in policy §7. |
| Account creation / account deletion URL | Not applicable | The app has no accounts. |
| Privacy policy URL | [PRIVACY POLICY URL] | ⚖️ Must be public and match privacy-policy.md. |
| Play Billing Library | Not declared as collected | ⚖️ Verify against Google's current published data-disclosure guidance for the Play Billing Library. If Google says it must be declared, add the data types it lists (likely under "Financial info → Purchase history"). |

## Related Play Console declarations (not part of the Data Safety form, listed so they stay consistent)
| Item | Draft answer | Note |
|---|---|---|
| Ads | "No, my app does not contain ads" | CEO decision D-004. |
| Target audience | 13 and over [or 18 and over] | Not directed at children. ⚖️ Counsel to choose; do not include under-13 groups (Families policy). |
| App access | All functions available without login; a TV on the same network is needed to test control | Provide reviewer notes. |
| Export / encryption | Uses standard TLS only (mass-market encryption) | Per legal guidelines §5; answer accurately. ⚖️ |
| News / health / financial features / government | No | – |

## Sign-off
| Role | Name | Date | Variant |
|---|---|---|---|
| Legal owner (G5) | | | |
| Outside counsel (⚖️ items) | | | |

# Google Play Data Safety Form · Draft Answers

> **DRAFT.** Ticket RIT-007. Needs gate G5 (Legal owner) before it is entered in Play Console, and must match [privacy-policy.md](privacy-policy.md). Items marked ⚖️ need counsel. Re-check against the live Play Console questions at submission time, because Google changes the form wording.
> Basis: docs/02-PRODUCT-SPEC.md (v1.0), docs/00-CEO-BRIEF.md §6 (freemium, one-time IAP, no ads), docs/04-LEGAL-GUIDELINES.md §3.

## Which variant to submit
| Variant | Use when | Status |
|---|---|---|
| **A – No data collected** | The build has no crash reporting / analytics SDK and no app server. **This is v1.0 per the ticket.** | Recommended for v1.0 |
| **B – Opt-in crash reports** | A crash reporting SDK has passed G2 + G3 and ships in the build. | Only after G2/G3 + form update before release (G5) |

Any new SDK, server or network endpoint means this file and the form must be updated **before** that build is promoted (G3/G5).

## Facts the answers rely on (engineering must confirm before submission)
1. No server run by us or a third party receives remote-control data, device lists, keystrokes, text or IPs (CLAUDE.md §2.1). Owner: CTO.
2. Ritmotu Plus purchases are checked on the device through the Play Billing Library only; there is no app backend receiving purchase tokens. Owner: CTO. [CONFIRM]
3. No ads SDK, no analytics SDK, no Firebase / Google Analytics in the v1.0 build. Owner: CTO. Verify with the merged dependency list in `THIRD_PARTY_NOTICES.md`.
4. Android Auto Backup is either turned off or excludes pairing keys / the ADB key. Owner: CTO + Security. [DECISION NEEDED]
5. Commands and typed text go only from the phone to the user's own TV on the local network.

## Variant A – answers
| Form question | Answer | Note |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | Data stays on the device or goes only to the user's own TV on the LAN. ⚖️ Counsel to confirm that sending keystrokes/text to the user's own TV on the local network is not "collection" under Google's definition (data transmitted off the device). |
| Is all of the user data collected by your app encrypted in transit? | Not shown / not applicable | The form skips this when the answer above is No. |
| Do you provide a way for users to request that their data is deleted? | Not shown / not applicable | We still document local deletion in the policy §7. |
| Account creation / account deletion URL | Not applicable | The app has no accounts. |
| Privacy policy URL | [PRIVACY POLICY URL] | ⚖️ Must be public and match privacy-policy.md. |
| Play Billing Library | Not declared as collected | ⚖️ Verify against Google's current published data-disclosure guidance for the Play Billing Library. If Google says it must be declared, add the data types it lists (likely under "Financial info → Purchase history"). |

## Variant B – answers (opt-in crash reports)
Fill the bracketed items from the chosen provider's own Data Safety guidance.

**Section 1: Data collection and security**
| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** |
| Is all of the user data collected by your app encrypted in transit? | **Yes** [confirm the provider uses HTTPS only] |
| Do you provide a way for users to request that their data is deleted? | **Yes**, by email to [CONTACT EMAIL] [confirm the provider supports deletion] ⚖️ |

**Section 2: Data types**
| Category → type | Collected | Shared | Processed ephemerally | Required or optional | Purposes |
|---|---|---|---|---|---|
| App info and performance → Crash logs | Yes | No (a processor acting for us is not "sharing" under Google's definition) | No | **Optional** (user opt-in) | Analytics [⚖️ or App functionality – choose per Google's purpose definitions] |
| App info and performance → Diagnostics | Yes, if the provider sends performance/diagnostic data | No | No | Optional | Analytics |
| Device or other IDs | Yes, **only if** the provider creates an installation ID | No | No | Optional | Analytics |
| Location, Personal info, Financial info, Messages, Photos/videos, Audio, Files, Calendar, Contacts, App activity, Web browsing, Health | **No** | No | – | – | – |

Must stay true for Variant B (policy §4): reports are off by default, can be turned off in Settings, and never include IPs, TV names, typed text, pairing codes or keys. If the provider cannot drop the sender's IP, the answers above (and possibly "Location → Approximate location") must be revisited. ⚖️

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
| Security (G3, Variant B only) | | | |
| Outside counsel (⚖️ items) | | | |

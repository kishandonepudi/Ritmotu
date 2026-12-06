# ATV Remote v2 schema provenance (RIT-009)
Checked 2026-12-06 with the GitHub license API (SPDX):
| Reference | License | Use |
|---|---|---|
| tronikos/androidtvremote2 | Apache-2.0 ✅ | Reference only. No text or code copied |
| louis49/androidtv-remote | MIT ✅ | Reference only |
| home-assistant/core (androidtv_remote) | Apache-2.0 ✅ | Reference only |
| google/polo-java | Repo not found ❌ | Removed from references |

The rule: our `.proto` is written by hand. Message and field numbers match the wire format because interoperability requires it; that is factual interface data, not copied expression. ⚖️ Counsel must confirm this, and the interoperability basis (EU Software Directive Art. 6, US §1201(f)), before release. This does not block the spikes (D-024).
Attribution: we credit these projects as references in THIRD_PARTY_NOTICES under a "Reference implementations (no code included)" heading.

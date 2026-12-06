# Ritmotu – TV Remote · Privacy Policy

> **DRAFT – NOT FOR PUBLICATION.** Ticket RIT-007. Needs gate G5 (Legal owner) and outside counsel review before it is published. Items marked ⚖️ need counsel. Text in `[SQUARE BRACKETS]` is a placeholder or an editor note and must be resolved or removed before publication.
> Policy version: 0.2-draft (aligned with CEO decisions D-010 to D-014) · Effective date: [EFFECTIVE DATE] · Last updated: [LAST UPDATED DATE]

## The short version
- Ritmotu works on your home Wi-Fi only. It talks directly from your phone to your TV.
- **We collect no personal data.** No account, no ads, no analytics, no tracking.
- Your saved TVs, pairing keys and settings stay on your phone. You can delete them at any time.
- The app has no crash-reporting or analytics tools built in.
- Purchases are handled by Google Play. We never see your card or payment details.

## 1. Who we are
Ritmotu – TV Remote ("Ritmotu", "we", "us") is published by [LEGAL ENTITY NAME], [REGISTERED ADDRESS]. ⚖️ Counsel to confirm the publishing entity and whether it is the "controller" (GDPR/UK GDPR) and "Data Fiduciary" (India DPDP Act).
Contact for any privacy question or request: **[CONTACT EMAIL]**.

Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates.

## 2. What the app does with data
Ritmotu finds TVs on your local network and sends remote-control commands to the TV you choose. All of this happens between your phone and your TV on your own network. **None of it is sent to us or to any server we or anyone else runs.**

| Data | Why the app uses it | Where it goes | Sent to us? |
|---|---|---|---|
| TV names and local IP addresses found on your Wi-Fi | To list TVs and connect to the one you pick | Stays on your phone | No |
| Button presses, touchpad swipes | To control your TV | Directly to your TV over your local network | No |
| Text you type with the in-app keyboard | To type into your TV's search or text fields | Directly to your TV; not stored by the app | No |
| Pairing certificate (Android TV / Google TV) | So your TV remembers your phone | Stored on your phone, protected by Android Keystore | No |
| ADB key (Fire TV) | So your Fire TV recognizes your phone after you tap "Allow" | Stored encrypted on your phone | No |
| Saved devices and settings | To reconnect to your last TV and remember your choices | Stored on your phone | No |
| Purchase status for Ritmotu Plus | To unlock Plus features | Confirmed with Google Play on your phone; there is no Ritmotu server | No |

**How your connection is protected.** Connections to Android TV and Google TV devices use encryption (TLS). Fire TV control uses ADB (Android Debug Bridge) over your local network. That connection is checked with a key you approve on the TV, but the commands themselves are **not encrypted** on your local network. Only use Fire TV control on a network you trust. The app shows this warning on the Fire TV setup screen. ⚖️ Counsel to confirm this disclosure wording.

**What we never do:** we do not record your voice, read your contacts, track your location, show ads, build profiles, sell data, or share data with data brokers.

## 3. Permissions and why we ask for them
| Permission | Why |
|---|---|
| Internet (`INTERNET`) | Android needs this for any network connection, including connections to a TV on your home network and to Google Play for purchases. We do not use it to send your data to our servers. |
| Network state (`ACCESS_NETWORK_STATE`) | To check whether you are connected to a network before we try to reach your TV. |
| Wi-Fi state (`ACCESS_WIFI_STATE`) | To check that you are on Wi-Fi, where your TV can be found. |
| Wi-Fi multicast (`CHANGE_WIFI_MULTICAST_STATE`) | To discover TVs on your network automatically (mDNS/NSD). |
| Local network access [EDITOR: exact permission name depends on the target Android version] | Newer Android versions ask you before an app can reach devices on your local network. We show an explanation first. Without it, the app cannot find or control your TV. |

The app asks for no other permissions. It does not use location, the microphone, the camera, contacts or storage access.

## 4. No crash reports or analytics
Ritmotu does not include any crash-reporting or analytics tool. If we ever add one, we will update this policy before that version ships, and it will stay off until you agree to it in the app.

If you have allowed your phone to share usage and diagnostics data with Google, Google may show us summary crash and performance statistics in the Google Play Console. Google collects that data under its own privacy policy; it does not identify you to us. ⚖️ Counsel to confirm this description of Play Console vitals.

## 5. Purchases through Google Play
Ritmotu Plus is a one-time in-app purchase made through Google Play Billing. Google processes the payment under its own terms and privacy policy (https://policies.google.com/privacy). We never receive your card number or billing address. The app receives a purchase confirmation from Google Play on your phone so it can unlock Plus features. The purchase is checked on your phone only; no Ritmotu server is involved. ⚖️ Counsel to confirm what, if anything, Google shares with the developer through the Play Console (for example order records) and how to describe it.

## 6. Google Play and Android
Google may collect data when you download apps from Google Play or use Android, under Google's own privacy policy. That is outside our control. Android may also offer to back up app data to your Google account. Ritmotu excludes your saved TVs, pairing certificates and the ADB key from Android backup and from transfer to a new phone, so they never leave this phone. After a restore or on a new phone, you pair your TVs again. Other app settings may be included in your Android backup if you have it turned on. ⚖️

## 7. How to delete your data
Because your data is stored only on your phone, you are in control:
- **Forget one TV:** use **Forget device** in the app. This removes that TV and its pairing keys and certificates from your phone. [EDITOR: add the exact in-app path once the UI is final.]
- **Delete everything:** use **Clear all data** in the app, which leaves no app data behind. You can also use Android **Settings → Apps → Ritmotu → Storage → Clear storage**, or uninstall the app. Each of these removes saved TVs, settings, the pairing certificate and the ADB key.
- **On the TV side:** you can remove the pairing in your TV's settings. On Fire TV you can turn off ADB debugging in Developer options at any time. Menu names differ between TV models.

## 8. Your rights
We do not hold personal data about you, so in most cases there is nothing for us to access, correct or delete. You still have these rights, and you can use them by emailing [CONTACT EMAIL]. We will reply within [RESPONSE PERIOD – ⚖️ counsel to set; legal limits differ by law].

**EU and UK (GDPR / UK GDPR).** You have the right to access, correct, delete, restrict or object to processing, to data portability, and to withdraw consent at any time. You can complain to your local data protection authority (in the UK, the Information Commissioner's Office). ⚖️ Counsel to decide whether an EU representative (GDPR Art. 27) and a UK representative are required, and to name them here if so.

**California (CCPA/CPRA).** We do not sell or share personal information, as those terms are defined in the CCPA, and we do not use or disclose sensitive personal information. In the past 12 months we have collected no personal information. You have the right to know, delete and correct, and the right not to be discriminated against for using these rights. ⚖️ Counsel to confirm whether the CCPA applies to us (business thresholds) and whether this notice is complete.

**India (Digital Personal Data Protection Act, 2023).** We process no digital personal data. You have the right to information, correction and erasure, grievance redressal, and to nominate another person. Grievance contact: [GRIEVANCE OFFICER NAME / ROLE], [CONTACT EMAIL]. If you are not satisfied with our response, you can approach the Data Protection Board of India. ⚖️ Counsel to confirm obligations and timelines under the DPDP Rules, 2025, and whether the consent notice must also be offered in Indian languages.

**Other places.** We aim to respect privacy rights wherever you live. Contact us with any request.

## 9. Children
Ritmotu is a general-audience utility and is not directed at children under 13. We do not knowingly collect personal information from children, and the app collects no personal information from anyone (COPPA). If you believe a child has sent us data (for example by email), contact [CONTACT EMAIL] and we will delete it. ⚖️ Counsel to confirm the Play Console target-age setting and whether the DPDP Act's rules on users under 18 (verifiable parental consent) apply.

## 10. Security
Pairing keys are stored using Android Keystore or encrypted storage. The app never writes keys, PINs, IP addresses or typed text to its logs. No method of storage or transfer is perfectly secure, but we design the app so your data never leaves your phone and home network.

## 11. Changes to this policy
If we change how the app handles data, we will update this policy and the "Last updated" date before the change ships. If a change means we would collect new data, we will ask for your consent in the app first.

## 12. Contact
[LEGAL ENTITY NAME] · [REGISTERED ADDRESS] · **[CONTACT EMAIL]**
Public URL of this policy: [PRIVACY POLICY URL] ⚖️ (must be public and linked from the store listing and the app)

# Google Play Console setup: Ritmotu – TV Remote
Owners: Release & DevOps + Docs & Growth · Legal check: G5 · Brand check: G4
⚠️ Create the app as a **draft only**. Do not send anything for review until the trademark is cleared (RIT-008), the legal ⚖️ items are closed, and G7 has passed.

## 0. Register the developer account (one-time, about 1–4 weeks with D-U-N-S)
Sign up at play.google.com/console/signup. Google's screens change often, so treat the field names below as a guide.

### 0.1 Prepare first
| Item | Notes |
|---|---|
| Company Google account | A new account owned by the company (not a personal Gmail), with 2-Step Verification on. Keep its recovery details with the CEO |
| **D-U-N-S number** | Free from Dun & Bradstreet; it can take up to ~30 days. The legal name and address must match the D-U-N-S record **exactly** |
| Organization website | Organization accounts ask for one. Use your company's existing website; Google may ask you to verify ownership (Search Console) |
| Official documents | Company registration certificate (and, in India, PAN/GST if asked) for identity verification |
| Contact person | Name, phone and email. Google verifies them by OTP. Kept private |
| Public support contact | A dedicated support email (and optionally a phone number). **Shown on Play** |
| Physical Android phone | The Play Console mobile app checks that you can access a real device |
| Payment card | US$25 one-time registration fee |

### 0.2 Sign-up form
| Field | What to enter |
|---|---|
| Account type | **Organization** (no 12-tester/14-day closed-test rule; personal accounts created after Nov 2023 have that rule) |
| Developer name (public) | Your company's legal or trading name for now. Switch to "Ritmotu" only after trademark clearance (RIT-008). It can be changed later |
| Organization name, type, size, address, phone | Exactly as on the D-U-N-S record |
| D-U-N-S number | From 0.1 |
| Website | Company website |
| Contact name/email/phone | Private contact person (OTP-verified) |
| Developer email/phone | The public support inbox |
| About your apps | Android experience; 1 app planned; monetization: in-app purchases; no ads |
| Pay | US$25, then complete identity and document verification when Google asks |

### 0.3 After approval
- **Payments profile (merchant account):** set it up before Ritmotu Plus goes on sale. It needs the business legal name, address, bank account and tax info (tax forms for your country, and US tax info if prompted). This is not needed for a free draft.
- **Users & permissions:** invite the Release owner with the minimum role. Never share the owner login.
- **Android developer verification:** Google now verifies app developers for certified Android devices. A verified Play Console account covers apps distributed through Play.

### 0.4 App-level prerequisites
- **Privacy policy URL:** it must be public. With no Ritmotu domain yet, host it on the company website (or Google Sites). Publish only after the ⚖️ placeholders in docs/legal/privacy-policy.md are filled and counsel has reviewed them.
- **Support email:** the same public inbox as in 0.2.

## 1. "Create app" form
| Field | Value |
|---|---|
| App name | `Ritmotu – TV Remote` (19/30 chars) |
| Default language | English (United States) – en-US |
| App or game | App |
| Free or paid | **Free** (Ritmotu Plus is an in-app purchase; a free app can never become paid) |
| Declarations | Tick Developer Program Policies and US export laws (we use standard TLS only) |

The package name is **not** entered here. It is fixed by the first AAB upload: `com.ritmotu.tvremote` (D-017, permanent).

## 2. App content (Policy → App content)
| Section | Answer |
|---|---|
| Privacy policy | Public URL (see §0) |
| App access | All functionality is available without special access. Note for reviewers: "Needs an Android TV, Google TV or Fire TV on the same Wi-Fi network." |
| Ads | **No**, the app has no ads (D-004) |
| Content rating | IARC questionnaire, category *Utility, Productivity, Communication or Other*. Answer No to violence, sexuality, language, controlled substances, gambling, user-to-user chat and sharing location. Expected result: Everyone / PEGI 3 |
| Target audience | **18 and over** (keeps us out of the Families policy; ⚖️ counsel to confirm, legal item 12) |
| News app | No |
| Data safety | **Variant A, "No data collected or shared"**, exactly as in docs/legal/data-safety-form.md (D-014) |
| Advertising ID | No, the app doesn't use the advertising ID |
| Government app | No |
| Financial features | None |
| Health | No |

## 3. Store settings
- **Category:** Tools. **Tags:** Remote control, Smart TV, Utilities (choose from Play's list).
- **Contact details:** the support email (required). Website optional (add it once you own the domain).

## 4. Main store listing (en-US)
**Short description** (79/80 chars):
> Wi-Fi remote for your TV. Works with Android TV, Google TV and Fire TV devices.

**Full description** (only claims that QA has tested; update it before release):
> Ritmotu turns your phone into a fast, private remote for your TV, with no account, no cloud and no ads.
>
> • Finds your TV on your home Wi-Fi in seconds
> • D-pad, OK, Back, Home, volume, mute, power and media keys
> • Touchpad mode with swipe gestures
> • Type on your phone to search on your TV
> • Save several TVs and switch between them in one tap
> • Home-screen widget and quick-settings tile
> • Light and dark themes, haptics and TalkBack support
>
> Private by design: everything stays on your local network. Ritmotu collects no personal data.
>
> Works with Android TV, Google TV and Fire TV devices on the same Wi-Fi network. Fire TV needs ADB debugging turned on once; the app walks you through it. Fire TV devices running Vega OS are not supported.
>
> Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates.

**Graphics**
| Asset | Spec | Status |
|---|---|---|
| App icon | 512×512 PNG, ≤1 MB | ✅ assets/brand/ritmotu-play-icon-512.png |
| Feature graphic | 1024×500 PNG/JPG, no alpha | ⏳ brand-ux-designer (no third-party logos or TV-maker imagery) |
| Phone screenshots | 2–8, 16:9 or 9:16, min 320 px | ⏳ after the MVP UI exists, from real app screens |

## 5. First release (later, G7)
Internal testing track first. Turn on Play App Signing at the first upload (the upload key stays in CI secrets). Run scripts/cleanup.ps1 before building the release (D-025).

# Legal & Compliance Guidelines
Owner: Legal & Compliance · This is operating guidance, **not legal advice**. Items marked ⚖️ need qualified counsel before launch.

## 1. Trademarks
- ⚖️ Run a clearance search for "Ritmotu" (USPTO, EUIPO, WIPO Madrid, India IP Office) in classes 9 and 42, then file in our launch markets.
- Name other brands only in plain text and only to describe compatibility (nominative fair use). No logos, no stylized marks, and never put them in our app name or icon.
- The required disclaimer goes in the store listing, the About screen and the website:
  > "Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates."
- Ritmotu is a sub-brand of Freetia and uses the Freetia tile (Brand guide §2). The About screen and the store listing also show the publisher line "by Freetia" (Brand guide §1, §10). The disclaimer text above is unchanged.
- The Freetia tile is cleared once for the family (Freetia kit §2.3, `FreetiaTV/standards/TRADEMARK_LOG.md`); the "Ritmotu" word search above stays Ritmotu's own.
- Disclaimer subject stays "Ritmotu" (legal-compliance, 2026-12-12). The publisher line already names Freetia; the disclaimer only needs to name the app, and changing accepted legal text needs the human Legal owner (gate G5).
- ⚖️ QUESTION to counsel: does the shared Freetia tile filing (classes 9, 38, 41) need class 42 added for its use as Ritmotu's icon? Tracked in `docs/legal/trademark-clearance-request.md` §2.

## 2. Interoperability and IP
- Clean-room only: no decompiled or proprietary code, and no copied resources from official apps. Write our protocol code from public open-source references and our own testing.
- ⚖️ Have counsel confirm that the interoperability use is acceptable in launch markets (e.g. EU Software Directive Art. 6, US 17 U.S.C. §1201(f)).
- Open source: only Apache-2.0, MIT or BSD licenses (no GPL or AGPL in the app). List every dependency in `THIRD_PARTY_NOTICES.md` and include the in-app "Open-source licenses" screen.

## 3. Privacy
- Default: **no personal data is collected or shared**. Device names and IPs stay on the phone.
- Comply with GDPR/UK GDPR, CCPA/CPRA, India DPDP Act 2023, and COPPA (the app is not aimed at children).
- ⚖️ The privacy policy is hosted at a public URL and linked in the store listing and the app.
- The Play Data Safety form must match the real behavior. Any SDK that adds data collection (crash reporting, billing) requires a form update before release (gate G3/G5).
- Optional crash reporting is opt-in, never sends IPs or typed text, and can be turned off in Settings.

## 4. Store policy (Google Play)
- No impersonation: the icon, name and screenshots must not suggest we are an official app (Deceptive Behavior and Impersonation policies).
- Listing claims must be true and tested. Never say "works with every TV".
- Payments only through Play Billing, with clear pricing and no dark patterns.
- Target the API level Play requires, and keep content rating and Data Safety up to date.

## 5. Other
- Terms of Use with "as is" warranty limits and a note that ADB is the user's choice ⚖️.
- Export: we use standard TLS only, which counts as mass-market encryption. Answer the Play export questions accurately.
- Accessibility: aim for WCAG 2.2 AA (and the EU Accessibility Act where it applies).
- Keep records: decision log, license list and policy versions in `docs/legal/`.

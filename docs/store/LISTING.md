# Google Play store listing — Ritmotu 1.0.0

> Owner: `docs-growth`. Entered in Play Console as a **draft** on 2026-12-14. Not sent for review: that stays a human step.
> Sources: Brand guide §1, §8, §10; Legal guide §1, §3, §4; Product spec F1–F11; CHANGELOG `[1.0.0]`.
> Character counts are Unicode characters as Play counts them. "•" and "–" count as 1. Multi-line fields include newlines.

## 1. App title — 19 / 30

```
Ritmotu – TV Remote
```

Publisher / developer name: **Freetia** (publisher line "by Freetia", Brand §1).

## 2. Short description — 74 / 80

```
Big-button TV remote for your phone. Easy for seniors. No account, no ads.
```

## 3. Full description — about 2,390 / 4,000

```
Ritmotu turns your phone or tablet into a simple, big-button remote for your TV. It works over your home Wi-Fi, with no account, no cloud, no ads and no IR blaster.

Works with Android TV, Google TV and Fire TV devices.

Made to be easy for everyone, including seniors
• Large keys with clear words on them: Power, Home, Back, Menu, Vol +, Mute.
• Big, high-contrast text that is easy to read, even with a large font size.
• Every button has a clear border, so you always know what you can press.
• The whole remote fits on one screen. No scrolling, no hunting for keys.
• Works on any phone or tablet, upright or sideways.

Pick your look
• Colorful: deep blue with bright, friendly keys. The default.
• Light: crisp white and blue, like a page of a book.
Change it any time in About.

Know which TV is which
• Ritmotu finds the TVs on your Wi-Fi by itself.
• Each TV shows its name, type and address, so two TVs with the same name are easy to tell apart.
• Rename a TV to something you'll recognise, like "Bedroom TV".
• Or add a TV yourself by typing its IP address.

Everything a remote does, and more
• D-pad and OK, or swipe on the touchpad to move around menus.
• Volume, Mute, Power, Back, Home, Menu and play, pause, rewind and fast forward.
• Assistant key opens your TV's assistant and search screen.
• Type with your phone keyboard to search on the TV. No more pressing letter by letter.
• Pair once with the code on your TV screen. Ritmotu remembers it and reconnects by itself.
• Power from a quick-settings tile, and a home-screen widget for Power, volume, Mute and Home.

Private by design
Ritmotu talks to your TV directly on your own network. What you press and type, and your list of TVs, never go to any server, ours or anyone else's. Forget a single TV, or use Clear all data to remove everything.

Good to know
• Your phone and your TV must be on the same Wi-Fi.
• Fire TV devices need network debugging turned on first. Ritmotu walks you through it. Fire TV connections are not encrypted, so use them only on a home network you trust.
• Not every device is supported. If yours isn't, Ritmotu tells you clearly.

Ritmotu by Freetia.

Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates.
```

Copy notes:
- Third-party names appear only in the compatibility line, the Legal §1 disclaimer (verbatim) and the Fire TV encryption warning, which names the device type so Android TV / Google TV users don't read it as applying to their TLS connection.
- "Assistant key" says only that it opens the TV's own assistant and search screen. Phone-mic voice is not claimed; it needs the mic permission and an ADR first.
- RELEASE BLOCKER (legal-compliance): the compatibility line claims Android TV / Google TV. QA must confirm key sending on a real Android TV / Google TV device before this goes live, or drop those names from the line. See docs/legal/play-submission-checklist.md.
- Not claimed: phone voice, Wake-on-LAN, DIAL, pricing or "every TV".

## 4. What's new

The 1.0.0 text, with versionCode 4, is in [docs/releases/1.0.0.md](../releases/1.0.0.md).

## 5. Category

- **Suggested:** Tools (application). Alternative: Entertainment. Final pick: Product.
- Content rating: complete the IARC questionnaire (no user content, no ads, not aimed at children per Legal §3).

## 6. Contact and links

| Field | Value |
|---|---|
| Contact email | `{{SUPPORT_EMAIL}}` (placeholder; owner to supply) |
| Website | `{{WEBSITE_URL}}` (optional; placeholder) |
| Privacy policy URL | `{{PRIVACY_POLICY_URL}}` (placeholder; must be a public URL, Legal §3) |

## 7. Screenshots

Captured on a real tablet from the signed 1.0.0 build, then framed with a one-line caption by `assets/store/render-store-frames.ps1`. Raw captures are in `assets/store/screenshots/1.0.0/phone` and `.../tablet`. The framed files Play uses are in `.../play`.

Phone, 1080x1920, in this order:

| # | Caption | Screen |
|---|---|---|
| 1 | Big keys. Clear words. | Remote, Colorful |
| 2 | Know which TV is which | Choose a TV |
| 3 | Pick your look | Look picker |
| 4 | Easy to read | Remote, Light |
| 5 | D-pad or touchpad | Touchpad |
| 6 | Type with your phone | Keyboard |
| 7 | Pair once, that's it | Pairing, Light |
| 8 | Private by design | About |

Tablet, 1920x1080, used for both 7-inch and 10-inch: remote Colorful, remote Light, look picker, TV list.

Capture rules:
- Neutral TV names only ("Living room TV", "Bedroom TV"). No real IP+MAC pairs (CLAUDE.md §2.4).
- No TV-maker photos, no TV screen content, and no captions that claim more than the app does.

## 8. Before this goes live

- [ ] G4 Brand sign-off (screenshots, captions, and the icon and feature graphic, which are still the old red art, not the D-037 R tile)
- [ ] G5 Legal sign-off (all claims, disclaimer, privacy URL, Data Safety form matches "no data collected")
- [ ] QA confirms every listed claim on real devices (Legal §4)
- [ ] Privacy policy "Effective date" placeholder replaced
- [ ] Placeholders in §6 replaced

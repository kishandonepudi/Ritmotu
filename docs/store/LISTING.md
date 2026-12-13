# Google Play store listing — Ritmotu v0.2.0

> Owner: `docs-growth`. **Draft. Not approved.** Needs gate G4 (Brand: CEO + Brand owner) and gate G5 (Legal owner) before it is entered in Play Console.
> Sources: Brand guide §1, §8, §10; Legal guide §1, §3, §4; Product spec F1–F11; CHANGELOG `[0.2.0]`.
> Character counts are Unicode characters as Play counts them. "•" and "–" count as 1. Multi-line fields include newlines.

## 1. App title — 19 / 30

```
Ritmotu – TV Remote
```

Publisher / developer name: **Freetia** (publisher line "by Freetia", Brand §1).

## 2. Short description — 65 / 80

```
Control your TV from your phone over Wi-Fi. No account, no cloud.
```

## 3. Full description — about 1,543 / 4,000 (1,520 text + 23 newlines)

```
Ritmotu turns your phone into a remote for your TV. It works over your home Wi-Fi, with no account, no cloud and no IR blaster.

Works with Android TV, Google TV and Fire TV devices.

What you can do
• Find TVs on your Wi-Fi automatically, or type in a TV's IP address.
• Pair once with the code shown on your TV. Ritmotu remembers it.
• Use the D-pad, OK, Back, Home, Menu, volume, Mute, Power and media keys.
• Swipe on the touchpad to move around menus, and tap to select.
• Type on your phone keyboard to search on the TV.
• Switch between saved TVs. Ritmotu reconnects to the last one you used.
• Press Power from a quick-settings tile, or use the home-screen widget for Power, volume, Mute and Home.

Your data stays on your phone
Ritmotu talks to your TV directly over your local network. Your keystrokes, typed text and list of TVs never go to any server, ours or anyone else's. Forget a single TV, or use Clear all data to remove every saved TV with its keys and certificates.

Good to know
• Your phone and TV must be on the same Wi-Fi.
• Fire TV devices need network debugging turned on first. Ritmotu walks you through it. Fire TV connections are not encrypted, so use them only on a home network you trust.
• Not every device is supported. If yours isn't, Ritmotu tells you clearly.

Ritmotu by Freetia.

Ritmotu is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates.
```

Copy notes:
- Third-party names appear only in the approved compatibility line, the Legal §1 disclaimer (verbatim) and the plain-text Fire TV encryption warning. The warning must name the device type so Android TV / Google TV users do not read it as applying to their (TLS) connection; it matches the in-app warning (legal-compliance, 2026-12-12). Other feature bullets stay brand-neutral.
- RELEASE BLOCKER (legal-compliance): the compatibility line claims Android TV / Google TV. It may go live only after QA verifies key sending on a real Android TV / Google TV device and the CHANGELOG known-limit is removed. Otherwise drop "Android TV, Google TV" from the line before submission. See docs/legal/play-submission-checklist.md.
- Ends with "Ritmotu by Freetia." and the disclaimer (Brand §10).
- Not claimed: voice, Wake-on-LAN, DIAL, pricing or "every TV". None shipped in 0.2.0.
- Known limits from the CHANGELOG are reflected honestly: unencrypted network-debugging connections, and unsupported devices.

## 4. What's new in 0.2.0 — 372 / 500 (366 text + 6 newlines)

> Next release: 0.3.0 (versionCode 3). Its text is in [docs/releases/0.3.0.md](../releases/0.3.0.md).

```
• Find TVs on your Wi-Fi, or enter an IP address.
• Pair with the code on your TV, or follow the guided setup.
• Remote keys, touchpad, and typing from your phone keyboard.
• Saved TVs, with auto-reconnect to the last one you used.
• Quick-settings Power tile and home-screen widget.
• Forget a TV, or clear all saved data.
• A clear message when a device isn't supported.
```

## 5. Category

- **Suggested:** Tools (application). Alternative: Entertainment. Final pick: Product.
- Content rating: complete the IARC questionnaire (no user content, no ads, not aimed at children per Legal §3).

## 6. Contact and links

| Field | Value |
|---|---|
| Contact email | `{{SUPPORT_EMAIL}}` (placeholder; owner to supply) |
| Website | `{{WEBSITE_URL}}` (optional; placeholder) |
| Privacy policy URL | `{{PRIVACY_POLICY_URL}}` (placeholder; must be a public URL, Legal §3) |

## 7. Phone screenshot shot-list (Brand §10: 2–8, 9:16, real screens, no device frames, no added claims)

| # | Screen | State to capture | Required |
|---|---|---|---|
| 1 | Remote | Connected; header tile + "Ritmotu" wordmark, D-pad, OK, Back, Home, volume, Power, media keys | Yes |
| 2 | Choose a TV | Discovery list with 2–3 found TVs plus the "enter IP address" option | Yes |
| 3 | Pairing dialog | "Enter the code on your TV" with code field | Recommended |
| 4 | Touchpad | Touchpad mode on the remote screen | Recommended |
| 5 | Keyboard | Text field open with a neutral word (for example "news") | Optional |
| 6 | Home screen | Widget (Power, volume, Mute, Home) and the quick-settings Power tile | Optional |
| 7 | About | Tile, wordmark, "by Freetia", version, disclaimer | Optional |

Capture rules:
- Use neutral TV names, for example "Living room TV" and "Bedroom TV". No default device names that contain third-party marks, and no real IP+MAC pairs (CLAUDE.md §2.4).
- No TV-maker photos, no TV screen content, no captions that add feature claims.
- Capture from a release-like build in the dark theme; no debug overlays.

## 8. Before this goes live

- [ ] G4 Brand sign-off (title, publisher line, screenshots, feature graphic)
- [ ] G5 Legal sign-off (all claims, disclaimer, privacy URL, Data Safety form matches "no data collected")
- [ ] QA confirms every listed claim on real devices (Legal §4: claims must be true and tested)
- [ ] Placeholders in §6 replaced

# Brand Guidelines
Owner: Brand & UX · Changes need gate G4 (CEO)

Ritmotu is a **sub-brand of Freetia**. This guide adapts the company kit (`FreetiaTV/standards/BRAND_KIT.md` v1.1, "the kit") to a phone remote. If this guide and the kit disagree on the Freetia mark, colours or type, the kit wins; raise a QUESTION to Brand & UX.

## 1. Name, publisher, voice
- **Store title:** "Ritmotu – TV Remote". **Wordmark and in-app name:** "Ritmotu". Never "RitMotu" or "RITMOTU" in running text.
- **Publisher line:** "by Freetia". Shown under the wordmark on About and in the store listing (§10). Never "Freetia Ritmotu" or "Ritmotu TV".
- **Tagline:** "Every TV. One tap." · **Promise:** fast, private, honest.
- **Voice:** short, friendly, plain words. No hype, no fear tactics, and never "official".

## 2. Logo
### 2.1 Assets
Ritmotu uses the Freetia tile unchanged: the white **"Guide F"** glyph on the `brand_blue → brand_violet` gradient (top-left to bottom-right). No Ritmotu-specific glyph exists or may be drawn (kit §2.2, sub-brands).

| Asset | Source | Use |
|---|---|---|
| Tile (gradient squircle + glyph) | `assets/brand/ritmotu-logo.svg`; in app `ic_brand_mark` copied from the kit | Header, splash, About, store art |
| Glyph (white, 108-unit grid) | `ic_launcher_foreground` copied from the kit | Adaptive-icon foreground and monochrome icon |
| Gradient background | `ic_launcher_background` copied from the kit | Adaptive-icon background |

Glyph path (copy, never redraw): `M40,31 A5,5 0 0 1 45,36 V72 A5,5 0 0 1 35,72 V36 A5,5 0 0 1 40,31 Z M54,31 H57 A5,5 0 0 1 57,41 H54 A5,5 0 0 1 54,31 Z M68,31 A4,5 0 0 1 68,41 A4,5 0 0 1 68,31 Z M54,47 H55 A5,5 0 0 1 55,57 H54 A5,5 0 0 1 54,47 Z M68,47 A5,5 0 0 1 68,57 A5,5 0 0 1 68,47 Z`

### 2.2 Required placements
| Placement | Spec |
|---|---|
| Launcher icon | Adaptive icon: gradient background + glyph foreground + glyph as monochrome layer. Label "Ritmotu" |
| Remote screen header | Top-left, tile at **30 dp**, wordmark "Ritmotu" to its right |
| Splash | SplashScreen API: `brand_ink` background, tile centred inside the icon safe circle; no wordmark |
| About | Tile 48 dp, wordmark, publisher line "by Freetia", version, disclaimer (Legal §1) |

- **Wordmark:** "Ritmotu", system sans Bold, letter-spacing −0.5%, `text_primary`. Gap to the tile = 40% of tile width (12 dp at 30 dp). The wordmark sits next to the tile, never inside it.
- **Clear space:** at least 25% of tile width on all sides (8 dp at 30 dp). **Minimum size:** 24 dp in-app.
- **Never:** recolour the glyph (white only, or `brand_ink` on light store backgrounds); outline, rotate, stretch or shadow it; put text inside the tile; redraw it by hand; add a remote, Wi-Fi arcs or a TV to it; use the retired coral "R" mark anywhere.

### 2.3 Trademark clearance (before any store submission)
- The **Freetia name and tile** are cleared once for the whole family, per kit §2.3: WIPO Global Brand Database, USPTO, IP India and EUIPO TMview; classes 9, 38, 41; result in `FreetiaTV/standards/TRADEMARK_LOG.md`; attorney confirms before filing. Ritmotu reuses that result and does not run its own search for the mark.
- The **"Ritmotu" word** is cleared separately, per Legal guide §1.
- Ritmotu may ship only after both are recorded. Check the log before each store submission.

## 3. Colour
Dark theme only, like the Freetia family. Only these nine tokens; no other hex values.

| Token | Hex | Ritmotu use |
|---|---|---|
| `brand_blue` | #4C8DFF | Primary actions, links, **connected state**, OK key, focus gradient start |
| `brand_violet` | #8B5CF6 | Gradient end (tile, pressed/focused fill), ambient glow |
| `brand_ink` | #0B0E14 | App background; label colour on `brand_blue` fills |
| `surface` | #161B26 | Cards, dialogs, widget background |
| `surface_variant` | #1F2633 | Remote keys, D-pad ring, inputs |
| `text_primary` | #FFFFFF | Titles, key labels and icons |
| `text_muted` | #9AA3B2 | Secondary text, "Connecting…", hints |
| `live_red` | #FF3B47 | **Not used** in Ritmotu (no LIVE content) |
| `error` | #FF5A5F | Errors and warnings |

**Contrast** (WCAG AA: body 4.5:1, text ≥ 18 sp and icons 3:1):
- `text_primary` on `brand_ink` 19:1. `text_muted` on `brand_ink` 7.4:1, on `surface` 6.8:1, on `surface_variant` 6.0:1.
- `brand_blue` as text on `brand_ink` 6.0:1, on `surface` 5.4:1, on `surface_variant` 4.7:1.
- `error` as text on `brand_ink` 6.3:1, on `surface` 5.6:1, on `surface_variant` 5.0:1.
- **Labels on `brand_blue` fills use `brand_ink` (6.0:1).** White on `brand_blue` is only 3.2:1 and white on `brand_violet` 4.2:1: white text on blue, violet or the gradient is allowed only at ≥ 18 sp Bold. The white glyph on the tile is a graphic (3:1) and passes.
- Never put `text_muted` on the gradient.
- Connected and primary actions share `brand_blue`, so state is never shown by colour alone: pair it with an icon and text ("Connected to Living room TV").

**High-contrast mode** (kit §3): background becomes pure black, `text_muted` becomes white, focus border goes from 2 to 4 dp. Follow the system "high contrast text" setting and the in-app toggle, if any.

Code tokens live in `res/values/colors.xml` and `ui/theme/Theme.kt`; change both together, names identical to the kit.

## 4. Typography
System sans only (Roboto on Android). **No bundled fonts.**

| Role | Size / weight | Example |
|---|---|---|
| Screen title | 22 sp Bold | "Choose a TV" |
| Section / dialog title | 18–20 sp Bold | "Enter the code on your TV" |
| Key label, row title | 16 sp SemiBold | "Home", device name |
| Body | 14–16 sp Regular | Help text |
| Caption | 12–13 sp | Device type, version on About |
| Overline | 11 sp Bold, +1 sp tracking, caps | "NEARBY TVS" |
| Badge | 10 sp Bold, caps | "NEW" |

- Nothing below 12 sp except overlines (11) and badges (10).
- Line height 1.3 em (em, not fixed sp) so text never clips.
- Text survives system font scale 1.3× (kit); also check 2.0× on Android 14+. Use `maxLines` + ellipsis, never fixed heights, for text containers.
- **Icons:** Material Symbols Rounded, 2 dp stroke look, 24 dp.

## 5. Layout
- **Grid:** 4 dp base; spacing scale 4, 6, 8, 12, 16, 20, 24, 32, 48.
- **Touch targets:** at least 48 × 48 dp for every interactive element, with 8 dp between key targets.
- **Edge-to-edge:** draw behind system bars, keep interactive content inside the system-bar and cutout insets; side margins 16 dp (24 dp on ≥ 600 dp width).
- **Sizes:** works from 360 dp wide phones to tablets, portrait and landscape.
- **Depth:** no screen is more than two levels below the remote screen.
- The kit's TV safe area, 3-pane browse and hint bar do **not** apply to Ritmotu.

## 6. Shape, elevation, motion
- **Radii:** 6 dp small wells, 8–10 dp rows, 12–16 dp keys, cards and dialogs, 50% for round keys, pills and chips.
- **Elevation:** tone, not shadows. Raised surfaces use `surface`/`surface_variant`; panels get a 1 dp white border at 8% alpha.
- **Pressed:** focus gradient fill or a 12% white overlay, 150 ms tween; ripple bounded to the key shape.
- **Focus** (keyboard, switch access): kit §6 focus state, 2 dp white border (4 dp in high contrast), scale 1.02–1.03, 150 ms.
- **Motion:** 150 ms press/focus, 300 ms fades, nothing over 400 ms, no bounce or parallax. Respect "Remove animations".
- **Ambient background** (kit §6): violet top-left 22%, blue bottom-right 16% over `brand_ink`; remote and device-list screens only, never behind dialogs or the keyboard sheet.

## 7. Components
| Component | Spec |
|---|---|
| Remote key | ≥ 48 dp target (56 dp visual for Home, Back, Volume), `surface_variant` fill, `text_primary` icon 24 dp, 12–16 dp radius or round. TalkBack label = action ("Volume up"), never the icon name |
| D-pad | Round, `surface_variant` ring, four arrow targets each ≥ 48 dp, centre OK key `brand_blue` with `brand_ink` "OK" label. Labels "Up", "Down", "Left", "Right", "OK", each read once |
| Status line | Under the header. Connected: `brand_blue` icon + "Connected to *TV name*". Connecting: `text_muted`. Error: `error` icon + plain message and next step. Polite live region |
| Version stamp | `v0.2.0 (N)` (versionName, then versionCode). 12 sp `text_muted` at 45% alpha (80% in high contrast), bottom right, 24 dp from the right edge and 8 dp above the bottom inset. Not focusable, hidden from TalkBack (About reads it). Every screen except dialogs and the keyboard sheet. The only sanctioned exception to the §3 contrast rule |
| Dialog | `surface`, 16 dp radius, 18–20 sp Bold title, body 14–16 sp. Primary button `brand_blue` fill, `brand_ink` label; secondary a `brand_blue` text button. Update dialog copy: "A new version of Ritmotu is ready. Update now to get the latest fixes and features." with **Update now** / **Later** |
| Home-screen widget | `surface` background, 16 dp radius, keys as above, `brand_blue` for the connected state; no tile or wordmark inside (the launcher label names it) |
| Quick-settings tile | Label "Ritmotu", subtitle = TV name or "Not connected". Material Symbols Rounded remote icon (system tints it); never the gradient tile |

## 8. Voice and copy
- Plain, short, friendly: "Can't reach your TV. Check it's on the same Wi-Fi.", not "Error ECONNREFUSED".
- Say what to do next. Sentence case everywhere except overlines and badges.
- **Compatibility line (the only approved form):** "Works with Android TV, Google TV and Fire TV devices."
- Name other companies' products only in plain text, for compatibility. Never "official".
- **Disclaimer (store listing and About):** see the Legal guide, §1.

## 9. Forbidden
- Google, Android TV, Google TV, Amazon or Fire TV logos, colours, fonts or icons.
- TV-maker product photos; imagery that imitates an official remote.
- New glyphs, colours or fonts outside this guide (gate G4).

## 10. Store assets (export from the vector sources)
| Asset | Size | Content |
|---|---|---|
| Play icon | 512 × 512 PNG, full bleed, no rounded mask | Tile gradient + glyph |
| Feature graphic | 1024 × 500, no alpha | Ambient background; tile and "Ritmotu" wordmark left, "by Freetia" below |
| Phone screenshots | 2–8, 9:16, each side 320–3840 px | Real app screens, no device frames, no added feature claims |
| TV banner | 1280 × 720 | **Only if a TV build exists** (none planned) |

Store listing: title "Ritmotu – TV Remote"; the full description ends with "Ritmotu by Freetia." and the Legal §1 disclaimer.

## 11. Reviewer checklist (`brand-ux-reviewer`)
- [ ] B1 Tile shown in every §2.2 placement from the kit's vector assets; wordmark "Ritmotu"; "by Freetia" on About
- [ ] B2 Colours from the nine tokens only; `brand_ink` labels on `brand_blue` fills
- [ ] B3 Text sizes from §4; nothing below 12 sp except overline/badge; em line heights; no bundled fonts
- [ ] B4 48 dp targets; edge-to-edge insets respected; works at 360 dp wide and on tablets
- [ ] B5 Every interactive element has a TalkBack label, a pressed state and the §6 focus state; reachable by keyboard and switch access
- [ ] B6 Depth ≤ 2 below the remote screen; status changes announced via live region
- [ ] B7 Copy follows §8; only the approved compatibility line; no third-party logos or "official"
- [ ] B8 Contrast meets §3; high-contrast mode readable; state never shown by colour alone

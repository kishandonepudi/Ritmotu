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
Ritmotu uses the Freetia tile, the `brand_blue → brand_violet` gradient (top-left to bottom-right), with its own white **"R"** glyph: rounded 10-unit strokes, the same weight as the Freetia "Guide F" (D-037, owner decision, overrides kit §2.2 for this app).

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
| Splash | SplashScreen API: `background` (off-white), tile centred inside the icon safe circle; no wordmark |
| About | Tile 48 dp, wordmark, publisher line "by Freetia", version, disclaimer (Legal §1) |

- **Wordmark:** "Ritmotu", system sans Bold, letter-spacing −0.5%, `brand_ink`. Gap to the tile = 40% of tile width (12 dp at 30 dp). The wordmark sits next to the tile, never inside it.
- **Clear space:** at least 25% of tile width on all sides (8 dp at 30 dp). **Minimum size:** 24 dp in-app.
- **Never:** recolour the glyph (white only, or `brand_ink` on light store backgrounds); outline, rotate, stretch or shadow it; put text inside the tile; redraw it by hand; add a remote, Wi-Fi arcs or a TV to it; use the retired coral "R" mark or the "Guide F" glyph for this app.

### 2.3 Trademark clearance (before any store submission)
- The **Freetia name and tile** are cleared once for the whole family, per kit §2.3: WIPO Global Brand Database, USPTO, IP India and EUIPO TMview; classes 9, 38, 41; result in `FreetiaTV/standards/TRADEMARK_LOG.md`; attorney confirms before filing. Ritmotu reuses that result and does not run its own search for the mark.
- The **"Ritmotu" word** is cleared separately, per Legal guide §1.
- Ritmotu may ship only after both are recorded. Check the log before each store submission.

## 3. Colour
**Light theme only (D-036)**, for older eyes, whatever the system dark-mode setting. The Freetia identity stays in the tile (§2) and the blue/violet hues; the bright kit blue and violet are too light for text on white, so text-bearing roles use deeper tones of the same hues. Only these tokens; no other hex values. App and feature code use `MaterialTheme.colorScheme` roles only, never `Color(0x…)`, `Color.White`, `Color.Black` or hex.

| Token | Hex | M3 role(s) | Ritmotu use |
|---|---|---|---|
| `brand_blue` | #4C8DFF | none | Tile gradient start, decoration. **Never text or a meaningful icon** (3.2:1 on white, 2.99:1 on `background`) |
| `brand_violet` | #8B5CF6 | none | Tile gradient end, decoration. Never text (4.2:1 on white) |
| `brand_ink` | #0B0E14 | onBackground, onSurface, onTertiaryContainer, scrim | Titles, body text, key labels and icons |
| `blue_deep` | #1942A8 | primary | Primary buttons (white label), links, connected state, focus ring |
| `blue_night` | #0B2A6E | onPrimaryContainer | Text on `blue_tint` |
| `blue_tint` | #DCE6FF | primaryContainer | Selected row, the current TV |
| `blue_soft` | #A9C4FF | inversePrimary | Action text on dark snackbars |
| `violet_deep` | #5427B3 | secondary | Secondary fills (white label), secondary accents |
| `violet_night` | #2E1470 | onSecondaryContainer | Text on `violet_tint` |
| `violet_tint` | #EDE5FF | secondaryContainer | Secondary containers |
| `background` | #F6F7FB | background, surfaceContainerLow | Soft off-white behind every screen, splash |
| `surface` | #FFFFFF | surface, surfaceContainerLowest, onPrimary/onSecondary/onError | Cards, dialogs, buttons, widget; label on deep fills |
| `surface_container` | #EEF1F6 | surfaceContainer | Sheets, grouped panels |
| `surface_container_high` | #E8ECF3 | surfaceContainerHigh | Raised panels, inputs |
| `surface_variant` | #E3E7EF | surfaceVariant, surfaceContainerHighest, surfaceDim | Remote keys, D-pad ring; the darkest ground that carries text |
| `text_muted` | #434A58 | onSurfaceVariant, tertiary | Secondary text, "Connecting…", hints |
| `outline` | #646C7C | outline | The 2 dp border on every button, card and input |
| `outline_variant` | #C4CAD6 | outlineVariant | Dividers only; never the only edge of something you can press |
| `ink_surface` | #1F2633 | inverseSurface | Snackbars, tooltips |
| `error` | #941218 | error | Error text, icons, destructive fills (white label) |
| `error_tint` | #FDE4E4 | errorContainer | Error banners |
| `error_night` | #5C0A0F | onErrorContainer | Text on `error_tint` |

The kit's `live_red` is not used (no LIVE content).

**Contrast, the "no white on white" rule.** Body text, labels and icons need **7:1** (WCAG AAA) against their ground; button and card borders need **3:1**, and **4.5:1** on `surface` and `background`. Text on grounds (WCAG 2.x relative luminance):

| Foreground | `surface` #FFFFFF | `background` #F6F7FB | `surface_container` | `surface_container_high` | `surface_variant` |
|---|---|---|---|---|---|
| `brand_ink` | 19.3 | 18.0 | 17.1 | 16.3 | 15.6 |
| `text_muted` | 8.9 | 8.3 | 7.9 | 7.5 | 7.2 |
| `blue_deep` | 8.8 | 8.2 | 7.8 | 7.4 | 7.1 |
| `violet_deep` | 9.1 | 8.5 | 8.0 | 7.6 | 7.3 |
| `error` | 8.9 | 8.3 | 7.9 | 7.5 | 7.2 |
| `outline` (border) | 5.3 | 4.9 | 4.7 | 4.5 | 4.3 |

Filled pairs: white on `blue_deep` 8.8, on `violet_deep` 9.1, on `error` 8.9, on `text_muted` 8.9; `blue_night` on `blue_tint` 10.7 (on `blue_soft` 7.7); `violet_night` on `violet_tint` 11.9; `error_night` on `error_tint` 11.6, `error` on `error_tint` 7.4; `background` on `ink_surface` 14.2, `blue_soft` on `ink_surface` 8.7.
- On `blue_tint` use `blue_night` (10.7); `blue_deep` there is 7.0, right at the floor.
- The white glyph on the gradient tile is a graphic and keeps the kit's 3:1 rule; it is the only white-on-colour that is not a label.
- State is never shown by colour alone: pair it with text and an icon ("Connected to Living room TV").

**How it is enforced.** `core-ui/src/test/.../RitmotuContrastTest.kt` computes the ratio of every text role against every ground and every on-X/X pair, plus the outline against every ground, and fails the build below the numbers above. Screen tests run the Compose accessibility checks (contrast and touch size). Any new token or role pairing must be added to that test.

**Buttons** (all screens): `RitmotuButton` / `RitmotuCard` from core-ui. Every button has a visible **2 dp `outline` border**, is at least **64 dp** tall, has a **text label** (never icon-only; an icon may sit beside the label) in `titleMedium`. Primary: `blue_deep` fill, white label. Others: `surface` fill, `brand_ink` label.

Code tokens live in core-ui `RitmotuColors.kt` and app `res/values/colors.xml` (only the ones resources use); change both together (gate G4).

## 4. Typography
System sans only (Roboto on Android). **No bundled fonts.** Sized for older eyes; line height about 1.4×.

| M3 style | Size / line / weight | Use |
|---|---|---|
| headlineSmall | 28 / 36 sp Bold | Screen title ("Choose a TV") |
| titleLarge | 26 / 34 sp Bold | Dialog and section titles |
| titleMedium | 20 / 28 sp SemiBold | Button labels, TV name in a row |
| titleSmall | 18 / 26 sp SemiBold | Small headings |
| bodyLarge | 20 / 30 sp | Main text, instructions |
| bodyMedium | 18 / 26 sp | Secondary text, TV address and type |
| labelLarge | 18 / 26 sp SemiBold | Key labels, chips |
| bodySmall / labelMedium | 16 / 24, 16 / 22 sp | Captions only (version on About) |
| labelSmall | 14 / 20 sp | Badges only |

- Body and labels 18 sp or more; nothing under 14 sp except the version stamp (§7).
- Must work at system font scale 2.0 with no clipping or overlap: wrap text and scroll; never fixed heights on text containers.
- **Icons:** Material Symbols Rounded, 2 dp stroke look, 24 dp.

## 5. Layout
- **Grid:** 4 dp base; spacing scale 4, 6, 8, 12, 16, 20, 24, 32, 48.
- **Touch targets:** buttons at least 64 dp tall (§3); every other interactive element at least 48 × 48 dp, with 8 dp between key targets.
- **Edge-to-edge:** draw behind system bars, keep interactive content inside the system-bar and cutout insets; side margins 16 dp (24 dp on ≥ 600 dp width).
- **Sizes:** works from 320 dp wide phones to tablets, portrait and landscape; lists and forms max ~560 dp wide, centred, on wide screens.
- **Depth:** no screen is more than two levels below the remote screen.
- The kit's TV safe area, 3-pane browse and hint bar do **not** apply to Ritmotu.

## 6. Shape, elevation, motion
- **Radii:** 6 dp small wells, 8–10 dp rows, 12–16 dp keys, cards and dialogs, 50% for round keys, pills and chips.
- **Elevation:** tone and borders, not shadows. White `surface` cards on the `background`, each with the 2 dp `outline` border; keys on `surface_variant`.
- **Pressed:** M3 state layer (ink at 10–12%), 150 ms tween; ripple bounded to the key shape.
- **Focus** (keyboard, switch access): 3 dp `blue_deep` border, scale 1.02–1.03, 150 ms.
- **Motion:** 150 ms press/focus, 300 ms fades, nothing over 400 ms, no bounce or parallax. Respect "Remove animations".
- **Ambient background:** none in the light theme; plain `background`.

## 7. Components
| Component | Spec |
|---|---|
| Remote key | ≥ 48 dp target (56 dp visual for Home, Back, Volume), `surface_variant` fill, 2 dp `outline` border, `brand_ink` icon 24 dp, 12–16 dp radius or round. TalkBack label = action ("Volume up"), never the icon name |
| D-pad | Round, `surface_variant` ring with `outline` border, four arrow targets each ≥ 48 dp, centre OK key `blue_deep` with white "OK" label. Labels "Up", "Down", "Left", "Right", "OK", each read once |
| Status line | Under the header. Connected: `blue_deep` icon + "Connected to *TV name*". Connecting: `text_muted`. Error: `error` icon + plain message and next step. Polite live region |
| Version stamp | `v0.2.0 (N)` (versionName, then versionCode). `bodyMedium` in `text_muted` at full strength (about 7:1), bottom right, 24 dp from the right edge and 8 dp above the bottom inset. Not focusable, hidden from TalkBack (About reads it). Every screen except dialogs and the keyboard sheet |
| Dialog | `surface`, 16 dp radius, `titleLarge` title, `bodyLarge` body. Primary button `blue_deep` fill, white label; secondary a `surface` button with `outline` border and `brand_ink` label (never a borderless text button). Update dialog copy: "A new version of Ritmotu is ready. Update now to get the latest fixes and features." with **Update now** / **Later** |
| Home-screen widget | White `surface` background with 2 dp `outline` border, 16 dp radius, `brand_ink` key icons (19.3:1); no tile or wordmark inside (the launcher label names it) |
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
- [ ] B2 Colours from §3 roles only (no hex in app code); white labels on `blue_deep` fills; `brand_blue`/`brand_violet` never as text
- [ ] B3 Text sizes from §4; body and labels ≥ 18 sp; works at font scale 2.0; no bundled fonts
- [ ] B4 Buttons 64 dp with 2 dp border and a text label; other targets 48 dp; edge-to-edge insets respected; works at 320 dp wide and on tablets
- [ ] B5 Every interactive element has a TalkBack label, a pressed state and the §6 focus state; reachable by keyboard and switch access
- [ ] B6 Depth ≤ 2 below the remote screen; status changes announced via live region
- [ ] B7 Copy follows §8; only the approved compatibility line; no third-party logos or "official"
- [ ] B8 Contrast meets §3; high-contrast mode readable; state never shown by colour alone

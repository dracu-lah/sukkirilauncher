# Sukkiri design system

Single source of truth for the look of the app and the website. Derived from code only: `app/src/app/sukkiri/UI.java`, `Pal.java`, `app/res/values/pal.xml`, `dimens.xml`, `styles.xml`, `app/res/drawable`. Units: dp for sizes, sp for type (scaled by the font size pref, 75 to 150 percent). The website maps 1dp = 1px, 1sp = 1px (`web/public/sukkiri.css`).

## 1. Colour roles

Six themes, seven slots each (`pal.xml`): bg, surf, field, track, text, dim, card. A slot of `0x00000000` is derived in `Pal.load`. A theme is dark when luminance of bg is below 0.4.

| Slot | Role | Ink | Paper | Dusk | Moss | Sand | Cocoa |
|---|---|---|---|---|---|---|---|
| bg | Screen background | #000000 | #FAF7F0 | #14102B | #0E140A | #EFE3CC | #1D130E |
| surf | Sheets, item cards, buttons at rest in bars | #212121 | #F1ECE0 | #241E48 | #1C2814 | #DFD0B2 | #31221A |
| field | Sheet dividers | #363636 | #E7E1D3 | derived | derived | derived | derived |
| track | Bar track, toggle off, buttons, disabled | #474747 | #D8D1C0 | derived | derived | derived | derived |
| text | Primary text, icons, fills | #E2E2E2 | #1C1B18 | #E9E4F7 | #E8EDDA | #2A2316 | #F2E6DB |
| dim | Secondary text, chevrons | #A0A0A0 | #66625A | derived | derived | derived | derived |
| card | Reserved (not read by the app) | #141414 | #F1ECE0 | derived | derived | derived | derived |

Derived: field = mix(bg, text, 0.14); track = mix(bg, text, 0.22); dim = mix(text, bg, 0.22). The search fields use `surf`. Alias in code: `fg` = text.

Pressed and focused overlay: `0x33FFFFFF` on dark themes, `0x22000000` on light (`UI.overlay`). Scrim: `0x4D000000` (`UI.SCRIM`).

## 2. Type

System font (no custom font). Title bar text is bold; everything else regular.

| Token | sp | Use |
|---|---|---|
| TS_DATE | 10.2 | Home date, battery text |
| TS_CAPTION | 12 | Row sub text (dim), Home bar labels, usage badge |
| TS_LABEL | 13 | Bottom bar cells |
| TS_ROW | 14 | Row title in cards |
| TS_HINT | 15 | Home swipe hint (bold) |
| TS_OPTION | 16 | Option rows, theme names, Permissions rows |
| TS_TITLE | 20 | Home app names |
| TS_CLOCK | 19.4 | Home clock |
| TS_BAR | 22 bold | Title bar |
| TS_INDEX | 10 | A-Z index letters, drawn in dp so the system font scale does not move them |

## 3. Spacing

| Token | dp |
|---|---|
| SP_1 / SP_2 / SP_4 | 8 / 16 / 32 |
| EDGE | 32 |
| CARD_M, CARD_PAD | 16 |
| ROW_MIN, ROW_PY | 48, 12 |
| TRAIL, CHEV | 32, 24 |
| BAR_X, BAR_TOP, BAR_BOX, BAR_ICON, BAR_GAP | 18, 50, 48, 32, 10 |
| BODY_TOP, BODY_BOTTOM, SEARCH_M | 32, 30, 24 |
| LIST_PAD | 50 |
| SWITCH_W x SWITCH_H | 30 x 18 |

Card list gap: 4 dp margin above and below each item card (8 dp between cards).

## 4. Radii and strokes

| Token | dp | Use |
|---|---|---|
| R_FIELD | 12 | Search field (app list and picker) |
| R_CARD | 10 | Item cards, Permissions card, Hidden/Home/Renamed cards |
| R_SHEET | 16 | Bottom sheet, top corners only |
| R_SMALL | 4 | Default `UI.box` |
| R_BAR | 3 | Home bars, battery pill |
| R_BTN | 20 | Buttons: sheet, Permissions (72 x 40 pill) |
| R_CELL | 8 | Bottom bar cells |
| Toggle | height / 2 | Pill |

`R_SCALE = 1` multiplies radii made by `UI.round`; 0 gives square corners. Strokes: 1 dp (dividers, unselected theme option); selected theme option 2 dp in the text colour; icon strokes 1.5 dp at the size they are drawn (24 dp icons at 24; `art_empty` is authored at 0.72 for its 50 dp so it lands at 1.5), round caps and joins. Exceptions kept for their look: back arrow at 32 dp (2.0), battery outline 1.25 and bolt 1.375.

## 5. Icons

24 dp vectors in `res/drawable`, tinted at run time with text or dim colour (`UI.icon` colour filter). Touch target 48 dp (`ICON_TOUCH`); list app icons 36 (`ICON_APP`). Stroke icons 1.5 dp, round caps and joins; filled icons have no stroke. `ic_back` mirrors in RTL; chevron (`ic_down`) points down for open groups, rotated toward the end for screens. Decorative icons are hidden from accessibility.

## 6. Components

- **Title bar** (`UI.titleBar`): 48 dp back box, 32 dp arrow, bold 22 sp title, 10 dp gap, 18 dp side padding, same x on every screen, title is an accessibility heading, back box content description "Back".
- **Icon row** (`PackScreen`): 56 dp fixed height, 40 dp icon, 16 dp gap to the name, radio dot at the end, 32 dp sides, 16 dp between rows. The only row that is not a card.
- **Item row** (`UI.item`): min height 48, padding 12 vertical, text column (14 sp, sub 12 sp dim with 4 dp gap) then a fixed 32 dp trailing slot (chevron, switch, icon or empty); card surface, radius 10.
- **Toggle** (`Toggle.java`): 30 x 18 dp pill; on = text colour track with bg-colour thumb, off = track colour with dim thumb; thumb radius = 9 - 3 = 6 dp.
- **Slider**: label and value on one line (14 sp, value dim), track below; font size 75 to 150 percent.
- **Bottom sheet** (`BottomSheet.java`): surf colour, `R_SHEET` top corners, `UI.SCRIM`, rows divided by 1 dp field colour, slide 250 ms.
- **Progress bar** (`Bar.java`): 140 x 6 dp from `dimens.xml` (`bar_w`, `bar_h`), `R_BAR` corners, track colour behind a text-colour fill.
- **Battery pill and bolt** (`Batt.java`): rounded rectangle, `R_BAR` corner (same as bars), filled to level; knocked-out bolt while charging; "!" at 15 percent or lower.
- **App row** (`AppListView.java`): label left, optional usage badge right (pill, text on track), row min height 47.6 dp (documented exception: 0.4 dp under 48, raising it would shift every row), list side padding 50 dp.
- **A-Z index**: hash plus A to Z, `TS_INDEX` in dp, 19 dp step, centred on the page, letters 35 dp from the end edge, 60 dp touch strip. While touched, letters within 5.3 steps of the finger bow 70 dp into the list and grow to 1.9x, with the current letter in a 46 dp track-colour bubble.
- **App list ends**: rows dissolve over 50 dp at the top and bottom (alpha fade, no overlay); 50 dp list padding keeps the first and last row clear of it.
- **Scroll to top**: 50 dp outlined disc, 30 dp from the end edge, shown once the list is scrolled by half a row.
- **Buttons** (`UI.btn`, `UI.btnBg`): 40 dp pill (`R_BTN`) drawn inside a 48 dp touch target (4 dp inset above and below); primary = text colour fill with bg text, others = track fill with text colour. Permissions rows: the whole row is the target (title and reason left, 72 x 40 visual right, wider only when the font needs it). Bottom bar cells: weight 1, 48 dp min, `TS_LABEL`, surf fill, `R_CELL`.
- **Search field** (`UI.search`): 48 dp, `R_FIELD`, surf fill, search icon, regular weight; shared by the app list and the picker.

## 7. Motion

All durations go through `UI.dur(ms)`, which returns 0 when the system animator duration scale is 0 (reduce motion); the swipe cue then stays still.

| Where | ms |
|---|---|
| Screen snap-back and fade-in, A-Z wave in and out | 120 |
| Sheet drag release | 150 |
| Sheet open and close, pager slide | 250 |
| Scroll to top glide | 450 |
| Swipe cue (`Cue.java`) | cycle 1800, rest 4000, 3 loops |

Haptics: light tick on touch, user can turn it off.

## 8. Rules

- No shadows or elevation (`styles.xml` sets window elevation 0); depth is surface colour only. No gradients, except the fade at both ends of the app list.
- Ink bg is exactly `#000000` (OLED off).
- Touch targets are at least 48 dp even when the glyph is smaller.
- Pressed and focused states are a flat translucent overlay, never a ripple, scale or lift.
- Standard Android names for anything the system has (Settings, Hidden apps, Status bar, Permissions, Notifications, Lock screen, All apps, Icon pack, Font size, App info, Back, Share, About). The Settings group that holds the text size and Status bar stays named "Font". Own wording only for theme names (Ink, Paper, Dusk, Moss, Sand, Cocoa) and Home labels.
- Window animations off (`windowAnimationStyle` null), window background black.

## 9. Website mapping

`web/public/sukkiri.css` holds one CSS variable per slot (`--bg --surf --field --track --text --dim --card`, plus `--press`), the radii, type and spacing tokens above. `web/src/pages/design-system/index.astro` swaps the slot variables between the six themes. Pages use the title bar, item rows, buttons, toggle, bar and sheet shapes defined in CSS, with no shadows and no gradients.

## 10. Conflicts

None open. Resolved with the code: bars 140 x 6 (dimens), radius 3 (`R_BAR`); one card radius (`R_CARD`); one button radius (`R_BTN`, bottom bar cells `R_CELL`); 13 and 15 sp are `TS_LABEL` and `TS_HINT`; component literals use the `UI` tokens; clock is 19.4 sp and list icons 36 dp as drawn.

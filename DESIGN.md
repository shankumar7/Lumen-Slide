# Design

World: **the curling sheet.** A stone glides on pebbled ice until something stops it, and the target is the house. The app borrows four things from that world: its type (condensed scoreboard numerals), its palette (ice, granite, house red, house yellow), its density (a clean sheet with a few hard-edged objects on it) and one signature move: **the beacon is drawn as the house and the crystal as a stone**, so the board reads as a curling sheet. Navigation, controls and layout stay standard Material 3.

Banned in this app: gradients of any kind on UI, glows and halos, violet or lavender, glass/blur, gradient text, infinitely pulsing or spinning decoration, eyebrow labels above headings.

## Colour

Flat colour only. Light is "rink under arena lights"; dark is "arena after hours". Both are first-class and follow the system setting.

| Role | Light | Dark | Use |
|---|---|---|---|
| background / surface | `#F5F7F7` | `#111415` | Ice / night ground |
| surfaceContainerLowest…Highest | `#FFFFFF` `#EEF2F2` `#E8EDED` `#E1E7E7` `#DAE1E1` | `#0C0F10` `#171B1C` `#1B2021` `#242A2C` `#2E3537` | Grouped rows, cells, sheets |
| onSurface | `#15191B` | `#E7ECEC` | Granite ink |
| onSurfaceVariant | `#4E585C` | `#A8B2B5` | Secondary text |
| outline / outlineVariant | `#7F898C` / `#CBD3D5` | `#768083` / `#384043` | Hairlines, dividers |
| primary (house red) | `#C21F28` | `#FF8B85` | The one primary action, current level, hint direction |
| primaryContainer | `#FFDAD7` | `#8C1820` | Selected/next level, highlighted pad key |
| tertiary (house yellow) | `#7A5900` | `#F2C14E` | Stars in text, streak |
| Star fill | `#F2B705` | `#F2B705` | Star icons only |
| error | `#B3261E` | `#FFB4AB` | Laser hit, failures |

Chapter pigments (flat, same in both themes, always paired with the chapter's tile glyph so colour is never the only cue): Dawn Courtyard granite `#4F5A5F`, Emerald Anchor `#1F8A4E`, Amber Sanctum `#C98A00`, Copper Rift `#A4532D`, Crimson Crown `#C21F28`.

## Board

- Ice: `#E8EFEF` with sparse pebble dots `#D2DCDD` (light); `#1A2123` with `#243032` (dark). Faint cell hairlines.
- Wall: granite block, flat `#3E474B`, lighter top band, 3 dp radius.
- Stop pad: emerald rounded square with a light foothold bar.
- Prism key: yellow diamond with an ink outline.
- Warp portals: pair A copper ring; pair B teal `#2B6E6A` rounded square ring.
- Laser: red cross on a pale red square.
- Beacon: the house, concentric rings red / white / yellow / white button; locked = grey outline rings.
- Crystal: a curling stone seen from above, granite disc with lighter rim and a red handle.
- Last slide leaves a short-lived sweep mark (two thin ink lines), not a glow.

## Type

Barlow (UI, body) and Barlow Condensed (headlines, numbers), self-hosted in `res/font`. Numbers use tabular figures.

| Role | Face | Size / weight |
|---|---|---|
| display/headline | Barlow Condensed | 36 / 32 / 28 / 24 sp, Bold–SemiBold |
| titleLarge | Barlow Condensed | 22 sp SemiBold |
| titleMedium/Small | Barlow | 16 / 14 sp SemiBold |
| body | Barlow | 16 / 14 / 12 sp Regular |
| label | Barlow | 14 SemiBold, 12 / 11 Medium |

## Shape and elevation

Radii: 8 dp (small cells), 12 dp (cards, sheets' inner blocks), 16 dp (board, bottom sheet top corners). Buttons use Material's stadium shape. Elevation is tonal (surface containers); no drop shadows except the bottom sheet scrim.

## Motion

- Stone slide: strong ease-out `cubic(0.23, 1, 0.32, 1)`, 90 ms + 22 ms per cell, capped at 260 ms. Portal hops cut instantly.
- Press feedback on custom pressables: scale 0.97 over 120 ms.
- Result sheet: slides up 280 ms with `cubic(0.32, 0.72, 0, 1)`, exits faster (180 ms).
- No idle animation on the board. The system "remove animations" setting is honoured by Compose's motion scale.

## Components

Material 3 only: TopAppBar, filled / tonal / outlined / text buttons, FilledTonalIconButton for the slide pad, ScrollableTabRow for chapters, AlertDialog for decisions, LinearProgressIndicator for real progress, DropdownMenu for secondary actions.

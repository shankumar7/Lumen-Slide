# Design

World: **a friendly curling rink.** A stone glides on ice until something stops it, and the target is the house. The stone is **Pebble**, the mascot: it smiles on the board, thinks while a hint is computed, winces on a laser hit and cheers on a clear. The look is playful and tactile (chunky buttons on a darker lip, candy colours, rounded type) in the spirit of habit and learning games, while the board stays clean and readable.

Banned in this app: gradients on UI, glows and halos, glass/blur, gradient text, infinitely pulsing or spinning decoration, and any text that relies on colour alone.

## Colour

Flat colour only. Light is warm paper; dark is a cosy night. Both are first-class and follow the system setting.

| Role | Light | Dark |
|---|---|---|
| background | `#FFF8EF` paper | `#1C1916` night |
| cards (surfaceContainerLowest) | `#FFFFFF` | `#2A2521` |
| onSurface | `#3A2C25` cocoa ink | `#F8EFE4` cream ink |
| onSurfaceVariant | `#85736A` | `#BFB0A2` |
| outlineVariant (lips of neutral surfaces) | `#EBDCCB` | `#433B34` |

Candy colours, each with a darker lip used as the 3D edge under buttons and cards: Coral `#FF6B4A`, Mint `#2FC48A`, Sunny `#FFC23D`, Sky `#3FB3F0`, Berry `#F2547A`, Tangerine `#FF8C3A`. Stars are `#FFC23D`. XP is always Sunny with a bolt icon.

Chapter colours (same in both themes, always paired with the chapter's tile glyph and name): Dawn Courtyard Sky, Emerald Anchor Mint, Amber Sanctum `#FFB020`, Copper Rift Tangerine, Crimson Crown Berry.

### Contrast rules

Every label must read in both themes; these two helpers enforce it:

- `inkOn(face)`: text and icons drawn **on** a candy fill. White only when it reaches 4.5:1; otherwise a deep ink of the same hue (5–7:1). Bright candies such as Mint, Sky and Sunny therefore carry dark ink, never white.
- `accentText(color)`: a candy colour used **as text** on the page. Bright on the dark theme, deepened to half brightness on light paper so it keeps at least 4.5:1.
- Screens without a `Scaffold` must provide `LocalContentColor` themselves, otherwise plain `Text` falls back to black and vanishes on the dark theme.

## Board

- Ice: a soft checkerboard, light blue on paper, deep blue-grey at night, inside a chunky card.
- Wall: a rounded stone block with a lighter top and two chips.
- Stop pad: a mint rounded square with a foothold bar.
- Prism key: a yellow gem. Warp portals: tangerine and sky rings. Laser: a berry cross on a pale square.
- House (goal): concentric rings; locked = grey rings until every gem is collected.
- The stone is Pebble seen from above. The last slide leaves short sweep marks.

## Type

Nunito (Medium to Black), self-hosted in `res/font`, OFL licence in `licenses/`.

| Role | Size / weight |
|---|---|
| display | 52 / 42 / 34 sp Black |
| headline | 30 Black, 26 / 22 ExtraBold |
| title | 20 / 17 / 15 sp ExtraBold |
| body | 17 / 15 / 13 sp SemiBold |
| label | 15 ExtraBold with slight tracking; smaller labels Bold |

## Shape and depth

Radii 8 / 12 / 16 / 20 / 28 dp. Buttons and cards are "chunky": a face sitting 3–6 dp above a darker lip. Pressing sinks the face onto the lip in 90 ms. No drop shadows.

## Motion

- Stone slide: strong ease-out `cubic(0.23, 1, 0.32, 1)`, 90 ms + 22 ms per cell, capped at 260 ms. Portal hops cut instantly.
- Result sheet: slides up 300 ms with `cubic(0.32, 0.72, 0, 1)`, exits in 180 ms. Confetti bursts once from Pebble.
- Celebration order: stars pop in one by one (overshoot `cubic(0.34, 1.56, 0.64, 1)`, a haptic tick per star earned), then XP counts up, each bonus chip pops in, the rank bar fills, and rank-up, daily-goal and badge cards land last with a haptic.
- No idle animation on the board other than Pebble's occasional blink.

## Rewards

- XP per clear: first clear 20, 10 per star, under par 15 or on par 10, no hints 5; a combo bonus for perfect first clears in a row (5 per extra clear, capped at 25); Daily Rift doubles everything. Replays pay 5 plus only what they improve (new stars 10 each, new best 10).
- Ranks: Pebble 0, Slider 100, Sweeper 300, Skip 700, Curler 1200, Hammer 2000, Champion 3200, Legend 5000.
- Daily goal: 100 XP, shown as a ring on the home screen.
- Ten badges, listed in Profile; locked ones show a padlock.
- Daily quests: three a day (always the Daily Rift, plus two picked by the date from clear levels, earn stars, perfect clears, no-hint clears, under par and earn XP). Each pays its XP once, when claimed.
- The result sheet shows at most two unlock cards; anything more is summed up in one "+N more" line.

## Navigation

- Four tabs in a bottom bar: Home (Coral), Levels (Sky), Quests (Tangerine), Profile (Mint). The selected tab gets a candy pill in its colour with an `inkOn` icon and a small spring lift; Quests carries a Berry count badge when rewards wait.
- Play and Daily Rift are full screen: the tab bar slides away and the system navigation bar hides (swipe up to show it for a moment). Back from a tab returns to Home.
- The result sheet never scrolls. By available height: roomy (760dp+) shows everything with up to two unlock cards; medium (620dp+) a smaller Pebble and one card; short drops Pebble and the subtitle and lists unlocks on one line. Anything still too tall is re-laid out wider and scaled down (`FitToHeight`), and the buttons stay put.
- Play adapts to height: under 700dp spacing, Pebble and the buttons shrink; under 600dp more so. Pebble's bubble grows with text size, info pills wrap, and button labels use `FitText` (one line, shrinks to fit).
- Checked at 320×568dp, 360×640dp, 412×915dp and at 1.3× font scale.

## Icon

- Pebble's face on Sky `#3FB3F0` with a white floor band; adaptive with a monochrome layer for themed icons.
- Settings (Profile): theme System / Light / Dark, and vibration on or off.

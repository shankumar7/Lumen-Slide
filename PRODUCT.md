# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
Casual players first: someone with a few spare minutes (a commute, a queue, a break) who wants to open the app, slide a crystal through one or two boards, and put the phone away. Completionists second: players chasing three stars on all 100 levels and keeping a Daily Rift streak. Both must be served on the same screens; quick play leads, progress (stars, par, best, streak) stays clearly visible without dominating.

## Product Purpose
Lumen Slide is an offline ice-sliding puzzle game. The crystal slides until something stops it; the player plans a route to the beacon in as few slides as possible. Success is a player who can resume in one tap, understands each new tile from its first board, and feels that beating par was earned.

## Positioning
Every board is verified by an exact breadth-first solver: par is the true optimum, hints come from the live board state, and from level 41 on, keys and lasers are only kept when they actually change the best route. The Daily Rift gives everyone the same seeded board each day.

## Operating Context
Played one-handed in portrait on Android phones, often in short bursts and with interruptions. Input is swipes on the board or a four-way pad. Fully offline except an optional update check against the project's GitHub Releases.

## Capabilities and Constraints
- 100 campaign levels in five chapters: Dawn Courtyard (1–20, walls), Emerald Anchor (21–40, stop pads), Amber Sanctum (41–60, prism keys), Violet Rift (61–80, warp portals), Crimson Crown (81–100, laser hazards).
- Daily Rift with streaks, stored separately from campaign progress.
- Moves, par, best and 1–3 stars per level; any hint caps a run at two stars; laser hits cost a move and can be undone; undo and restart.
- Distribution is APKs on GitHub Releases, built and signed by CI with one stable release key. The app checks for a newer release on launch and on demand, shows the notes, downloads the APK and hands it to Android's installer.
- Kotlin, Jetpack Compose, Material 3; minSdk 24, targetSdk 36. Light and dark themes both follow the system setting.

## Brand Commitments
- Name: Lumen Slide. Tile vocabulary: crystal, beacon, walls, stop pads, prism keys, warp portals, lasers.
- Owner direction (binding): no purple or blue gradient styling, no "sloppy" glow-and-gradient look. The previous neon-on-obsidian look is retired.

## Evidence on Hand
No testimonials, ratings, download counts or press exist. Do not invent any.

## Product Principles
1. One tap to play: the next unplayed board, or today's Daily Rift, is always the most obvious action.
2. The board is the hero; chrome stays quiet around it.
3. Every tile reads at a glance by shape as well as colour.
4. Progress is honest: stars, par and best come straight from the solver and the player's real runs.

## Accessibility & Inclusion
Tiles must be distinguishable without colour (shape-coded). Touch targets at least 48 dp. Text in sp so it follows the system font size. Respect the system "remove animations" setting.

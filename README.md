<img src="docs/icon.png" alt="Lumen Slide icon: Pebble the curling stone" width="96" align="right">

# Lumen Slide

[![Latest release](https://img.shields.io/github/v/release/shankumar7/Lumen-Slide?label=release)](https://github.com/shankumar7/Lumen-Slide/releases/latest)
[![Release build](https://github.com/shankumar7/Lumen-Slide/actions/workflows/release.yml/badge.svg)](https://github.com/shankumar7/Lumen-Slide/actions/workflows/release.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Platform: Android 7.0+](https://img.shields.io/badge/platform-Android%207.0%2B-3DDC84.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg)

An offline Android sliding puzzle game built with Kotlin and Jetpack Compose. Slide a curling stone across 100 ice boards, collect keys, use portals and stop pads, and stop it in the house in as few moves as possible.

## Download

Get the latest APK from [Releases](https://github.com/shankumar7/Lumen-Slide/releases/latest) and open it on your phone. Android asks once to allow installs from your browser. After that, the game updates itself over the air: it checks for a new release on launch, when you come back to it, and from **Profile → Check for updates**. On Wi-Fi it downloads the new version in the background, so installing is one tap on the **Version x is ready** card. Your progress stays.

Coming from 1.1.0: uninstall it first. 1.2.0 and later are signed with a new release key, so Android won't install them over 1.1.0.

## Versions

The current release is **1.4.0**. Each release's notes are in `release-notes/` and on the [Releases](https://github.com/shankumar7/Lumen-Slide/releases) page.

| Version | Released | Highlights |
| --- | --- | --- |
| [1.4.0](https://github.com/shankumar7/Lumen-Slide/releases/tag/v1.4.0) | 2026-12-10 | New Pebble app icon, a bottom tab bar, daily quests with a streak week strip, a Profile tab with stats and settings (theme, vibration), full-screen play and a result screen that fits without scrolling. |
| [1.3.0](https://github.com/shankumar7/Lumen-Slide/releases/tag/v1.3.0) | 2026-12-10 | Playful redesign with Pebble the mascot, XP points, ranks, a daily goal, badges and combos, and over-the-air updates that download on Wi-Fi. |
| [1.2.1](https://github.com/shankumar7/Lumen-Slide/releases/tag/v1.2.1) | 2026-12-08 | Maintenance release. No gameplay changes; first update delivered through the in-app updater. |
| [1.2.0](https://github.com/shankumar7/Lumen-Slide/releases/tag/v1.2.0) | 2026-12-08 | Curling-sheet redesign with light and dark themes, Daily Rift, in-app updates, fairer lasers and hints. Signed with a new release key. |
| [1.1.0](https://github.com/shankumar7/Lumen-Slide/releases/tag/v1.1.0) | 2026-12-06 | Home screen polish and GitHub release update checks. |

## Screenshots

| | Home | Levels | Quests |
| --- | --- | --- | --- |
| Light | ![Home, light theme](docs/screenshots/home_light.png) | ![Level path, light theme](docs/screenshots/levels_light.png) | ![Daily quests, light theme](docs/screenshots/quests_light.png) |
| Dark | ![Home, dark theme](docs/screenshots/home_dark.png) | ![Level path, dark theme](docs/screenshots/levels_dark.png) | ![Daily quests, dark theme](docs/screenshots/quests_dark.png) |

| | Profile | Play | Level cleared |
| --- | --- | --- | --- |
| Light | ![Profile, light theme](docs/screenshots/profile_light.png) | ![Playing a level, light theme](docs/screenshots/play_light.png) | ![Level cleared with XP, light theme](docs/screenshots/cleared_light.png) |
| Dark | ![Profile, dark theme](docs/screenshots/profile_dark.png) | ![Playing a level, dark theme](docs/screenshots/play_dark.png) | ![Level cleared with XP, dark theme](docs/screenshots/cleared_dark.png) |

## Features

- 100 levels across five chapters, with boards that grow from 5×5 to 9×9.
- Five puzzle mechanics: walls, stop pads, keys, portals, and laser hazards.
- Offline progress tracking with best moves and up to three stars per level.
- Haptic feedback for slides, key pickups, laser hits, each star and every unlock. It can be turned off in Profile.
- A bottom tab bar with Home, Levels, Quests and Profile. It slides away during play, and the phone's navigation bar hides for a full-screen board.
- Three daily quests with bonus XP, a week strip of Daily Rift clears, and current and longest streaks.
- A Profile tab with your rank, stats, all badges, chapter mastery and settings.
- XP for every clear: first clears, stars, beating par and playing without hints all score, and perfect first clears in a row build a combo. Replays pay for improvements only.
- Eight ranks from Pebble to Legend, a 100 XP daily goal ring, and ten badges to collect.
- Fits small phones and large text sizes: the play screen and result screen adapt to the screen's height instead of cutting anything off.
- A celebratory result screen that fits any screen without scrolling: stars pop in, XP counts up bonus by bonus, the rank bar fills, and rank-ups, the daily goal and new badges land with confetti.
- Daily Rift: a new seeded board every day, with a mechanic mix that rotates through the week and a streak counter.
- Hints computed from the current board state, plus undo and restart controls. A hint caps that run at two stars.
- Laser hits send the stone back to the start but cost one move and can be undone.
- From Amber Sanctum on, every generated level is checked so that its keys and lasers actually change the best route.
- Swipe input and directional buttons.
- Over-the-air updates from GitHub Releases: checks on launch and on return, downloads in the background on Wi-Fi, then one tap hands the APK to Android's installer.
- Light and dark themes that follow the system setting, or can be set in Profile. The design system is documented in `DESIGN.md`, the product brief in `PRODUCT.md`.

## Chapters

| Chapter | Levels | Mechanic |
| --- | ---: | --- |
| Dawn Courtyard | 1–20 | Sliding and walls |
| Emerald Anchor | 21–40 | Stop pads |
| Amber Sanctum | 41–60 | Prism keys |
| Copper Rift | 61–80 | Warp portals |
| Crimson Crown | 81–100 | Laser hazards |

## Build

Open the project in Android Studio, or build a debug APK from the repository root. Use JDK 17 or newer (CI uses 21) and Android SDK 36.

```bash
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Update checks use GitHub's latest-release API and require the repository and its releases to be public. If the feed cannot be reached, the game remains playable and the check can be retried from the home screen.

## Releases

Pushing a tag such as `v1.2.1` runs `.github/workflows/release.yml`. It runs the engine and ViewModel tests, builds a release APK signed with the project's release key, and publishes it to GitHub Releases as `LumenSlide-v1.2.1.apk`, using `release-notes/v1.2.1.md` as the notes when that file exists (otherwise GitHub generates them). Pushes to the development branch `sun/zen-ride-3jicxy` run the same build as a dry run that publishes nothing.

To cut a release:

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`. The tag must match `versionName`, because the in-app update check compares the two.
2. Optionally add `release-notes/vX.Y.Z.md`, then push to `main`.
3. Create the tag on `main`, which starts the build:

   ```bash
   gh api repos/shankumar7/Lumen-Slide/git/refs -f ref=refs/tags/vX.Y.Z -f sha="$(gh api repos/shankumar7/Lumen-Slide/commits/main -q .sha)"
   ```

4. Follow it with `gh run watch`, and check the result with `gh release view vX.Y.Z`.

The workflow needs three repository secrets: `KEYSTORE_BASE64` (the base64-encoded keystore, key alias `upload`), `STORE_PASSWORD` and `KEY_PASSWORD`. Set them with `gh secret set`. Keep a private backup of the keystore: Android only installs an update over an existing install when both are signed with the same key.

Builds run on GitHub-hosted runners, which are free for public repositories. The repository has to stay public for the in-app update check and download to work without a login.

## Stack

- Kotlin, Jetpack Compose, and Material 3
- MVVM with `StateFlow`
- Room for local progress storage
- A deterministic puzzle engine with breadth-first search for optimal routes

## License

Lumen Slide is released under the [MIT License](LICENSE). Copyright (c) 2026 Pitta Shankumar.

The bundled Nunito font is by The Nunito Project Authors and is licensed separately under the [SIL Open Font License 1.1](licenses/Nunito-OFL.txt).

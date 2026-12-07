# Lumen Slide

An offline Android sliding puzzle game built with Kotlin and Jetpack Compose. Guide a crystal across 100 frictionless mazes, collect keys, use portals and stop pads, and reach each level's beacon in as few moves as possible.

## Screenshot

![Lumen Slide home screen running in the Android emulator](docs/screenshots/home.png)

## Features

- 100 levels across five chapters, with boards that grow from 5×5 to 9×9.
- Five puzzle mechanics: walls, stop pads, keys, portals, and laser hazards.
- Offline progress tracking with best moves and up to three stars per level.
- Haptic feedback for slides, key pickups, laser hits and level clears.
- Daily Rift: a new seeded board every day, with a mechanic mix that rotates through the week and a streak counter.
- Hints computed from the current board state, plus undo and restart controls. A hint caps that run at two stars.
- Laser hits send the crystal back to the start but cost one move and can be undone.
- From Amber Sanctum on, every generated level is checked so that its keys and lasers actually change the best route.
- Swipe input and directional buttons.
- Automatic release checks on launch with a manual check and release link in the home screen.

## Chapters

| Chapter | Levels | Mechanic |
| --- | ---: | --- |
| Dawn Courtyard | 1–20 | Sliding and walls |
| Emerald Anchor | 21–40 | Stop pads |
| Amber Sanctum | 41–60 | Prism keys |
| Violet Rift | 61–80 | Warp portals |
| Crimson Crown | 81–100 | Laser hazards |

## Build

Open the project in Android Studio, or build a debug APK from the repository root. Use JDK 11 or newer and Android SDK 36.

```bash
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Update checks use GitHub's latest-release API and require the repository's release feed to be public. If the feed cannot be reached, the game remains playable and the check can be retried from the home screen.

## Stack

- Kotlin, Jetpack Compose, and Material 3
- MVVM with `StateFlow`
- Room for local progress storage
- A deterministic puzzle engine with breadth-first search for optimal routes

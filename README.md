# Lumen Slide

**Lumen Slide** is an offline Android puzzle game built with **Kotlin**, **Jetpack Compose**, and **Room**. Swipe or tap directional controls to glide a luminous crystal puck across frictionless obsidian labyrinths—progressing smoothly from simple 2-move introductory puzzles to multi-mechanic 9×9 boards across **100 levels**.

---

## Highlights

- **100 Progressive Levels across 5 Chapters** — Every level is deterministically generated (with handcrafted tutorials for every new mechanic) and mathematically verified solvable via an exact Breadth-First Search (BFS) shortest-path solver.
- **100% Offline & Local Persistence** — Completed levels, best move counts, and star ratings (up to **300 stars**) are saved locally with Room SQLite.
- **Smart Live Hint Engine** — Tap **Hint** at any point during a level to run the live BFS solver from your current board state and highlight the exact optimal next move.
- **Tactile Gameplay & Polish** — Smooth animated puck glides with fading luminous trails, paired swirling warp portals, haptic feedback, undo stack, quick restart, swipe gestures + accessible D-pad controls, and a **Free Play** toggle to jump into any of the 100 levels at any time.

---

## 5-Chapter Difficulty Progression

| Chapter | Title | Levels | Grid Size | New Mechanic |
| :--- | :--- | :---: | :---: | :--- |
| **01** | **Dawn Courtyard** | 1 – 20 | 5×5 → 6×6 | Pure frictionless sliding & obsidian wall stops |
| **02** | **Emerald Anchor** | 21 – 40 | 6×6 → 7×7 | **Stop Pads** — catches your puck mid-slide in open space |
| **03** | **Amber Sanctum** | 41 – 60 | 7×7 | **Prism Keys** — collect all golden crystals to unlock the Goal Beacon |
| **04** | **Violet Rift** | 61 – 80 | 7×7 → 8×8 | **Warp Portals** — paired vortex rings that teleport the puck while preserving momentum |
| **05** | **Crimson Crown** | 81 – 100 | 8×8 → 9×9 | **Laser Hazards** — avoid crimson emitters while combining every mechanic |

### Star Rating Rules
- **3 Stars** — Finish in `<= Par` moves (matches the mathematically optimal BFS shortest path)
- **2 Stars** — Finish within `Par + 2` moves
- **1 Star** — Complete the level in any number of moves

---

## Architecture & Tech Stack

- **UI:** Jetpack Compose + Material Design 3 (`Canvas` game renderer, edge-to-edge dark obsidian theme, adaptive layouts, custom bundled typography via `Space Grotesk`, `Plus Jakarta Sans`, and `JetBrains Mono`)
- **Architecture:** MVVM (`GameViewModel` + unidirectional `StateFlow` UI states + Repository pattern)
- **Local Database:** AndroidX Room (`GameDatabase`, `LevelProgressDao`, `LevelProgressEntity`) with KSP code generation
- **Puzzle Engine:**
  - `PuzzlePhysics.kt` — Pure deterministic slide simulator & exact BFS optimal solver (`solveOptimal`)
  - `LevelGenerator.kt` — Handcrafted mechanic intro puzzles (Levels 1–3, 21, 41, 61, 81) + deterministic seeded generator verified against BFS move bands for all 100 levels

### Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge activity & top-level screen transitions
├── data/
│   ├── GameDatabase.kt           # Room SQLite singleton
│   ├── LevelProgressDao.kt       # Reactive Flow queries & upserts
│   ├── LevelProgressEntity.kt    # Saved best moves & star ratings per level
│   └── ProgressRepository.kt     # Data abstraction layer
├── game/
│   ├── GameModels.kt             # Chapters, tile types, level & slide result models
│   ├── PuzzlePhysics.kt          # Deterministic slide physics & BFS shortest-path solver
│   └── LevelGenerator.kt         # Deterministic 100-level builder & cache
└── ui/
    ├── GameViewModel.kt          # Game loop state, undo history, live hints, Room sync
    ├── screens/
    │   ├── HomeScreen.kt         # Hero banner, overall progress, 5 chapter cards
    │   ├── LevelSelectScreen.kt  # Chapter tabs, 100-level grid, Free Play toggle
    │   ├── PlayScreen.kt         # HUD, controls, D-pad, level complete overlay
    │   └── GameBoardCanvas.kt    # Custom Compose Canvas renderer & swipe gestures
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## Building & Testing

### Prerequisites
- Android Studio (Ladybug or newer) / JDK 11+
- Android SDK 36 (minimum supported SDK: Android 7.0 / API 24)

### Build APK
```bash
./gradlew :app:assembleDebug
```

### Run Unit Tests (Verifies All 100 Levels)
```bash
./gradlew :app:testDebugUnitTest
```
`LevelGeneratorTest` generates and solves all 100 levels (`1..100`) with the BFS solver to guarantee every level is solvable, has an accurate par move count, and increases in difficulty from Chapter 1 to Chapter 5.

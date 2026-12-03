# Grace Manager

A lightweight, offline-first price board for a vegetable and grocery shop. Built with Kotlin and XML views — no Compose, no database, no analytics, no network permission.

Grace Manager shows Malayalam and English names side by side, lets you edit prices inline, and persists everything on the device with SharedPreferences + JSON.

**[Download the latest APK](https://github.com/appugod5679/grace-price-board/releases/latest)** · Android 7.0+ (API 24)

## Features

- **Bilingual price table** — Malayalam and English name on every row.
- **Live search** — matches either Malayalam or English names as you type.
- **Inline price editing** — tap a price, type, and it saves immediately.
- **One-tap units** — tap the badge to cycle `kg → g → pc → ltr → ml`.
- **Add / edit / delete** — compact dialog with both names, price and unit chips.
- **Light & dark themes** — moon/sun toggle in the top bar, persisted immediately with `AppCompatDelegate`.
- **Offline by design** — 19 default items seeded on first launch, stored locally as JSON. Zero permissions.
- **No heavy libraries** — Android SDK + Material Components + Gson only.

## Screens

| Light | Dark |
| --- | --- |
| ![Grace Manager light mode](docs/light.png) | ![Grace Manager dark mode](docs/dark.png) |

## Screen layout

Single `MainActivity` with a fixed table header, a `RecyclerView` of price rows, and a top bar with the theme toggle and **Add** action.

## Build

Requirements: JDK 17 and Android SDK 34.

```bash
./gradlew assembleDebug
```

The APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Data model

Each item stores `id`, `malayalamName`, `englishName`, `price` and `unit`. The full list is serialized with Gson into a single SharedPreferences key (`grace_manager` / `price_board_items`). The theme choice is stored in the same preferences file.

## Default items

Onion, Tomato, Bitter Gourd, Cucumber, Ivy Gourd, Chayote, Okra, Cluster Beans, Long Beans, Beans, Drumstick, Carrot, Green Chilli, Ginger, Garlic, Cabbage, Capsicum, Lemon and Potato — all priced per kg.

## Project structure

```
app/src/main/java/com/grace/manager/
├── GraceApp.kt              # Applies saved theme before first Activity
├── MainActivity.kt          # Search, filtering, theme toggle, list actions
├── data/
│   ├── Item.kt              # Model + price formatting
│   └── ItemStore.kt         # SharedPreferences + Gson store, seed data
└── ui/
    ├── ItemAdapter.kt       # Table rows + inline price/unit editing
    └── ItemDialog.kt        # Compact add/edit/delete dialog
```

## License

MIT

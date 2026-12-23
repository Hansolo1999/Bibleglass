# Selah Bible (Android)

A peaceful, offline-first Bible Android app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room (with FTS4)**, **DataStore**, and **MVVM**.

Designed around a luminous **glassmorphism** UI — frosted translucent surfaces, softly drifting blurred ambient light orbs, thin specular hairline borders, rounded geometry, warm serif reading typography, and high-contrast legibility in both **Obsidian Dark** and **Alabaster Light** themes.

## Screens & Features

1. **Home** — Daily verse (deterministically picked from your installed translation, with serene empty state before import), Continue Reading card, Recently Opened horizontal strip, and Quick Bible Access tiles.
2. **Bible** — Old & New Testament book/chapter picker sheet, chapter transitions, toggleable superscript verse numbers, inline quick typography bar, multi-verse selection with floating glass action bar (Copy, Share, Bookmark, Add Note).
3. **Search** — Fully offline word, phrase, and Bible reference search (`John 3:16`, `1Cor 13:4-7`, `Ps 23`) backed by SQLite FTS4 with highlighted matches, testament filters, and recent searches.
4. **Library** — Canonical bookmarks and personal notes linked by book/chapter/verse so they remain intact even when switching or updating translations.
5. **Settings** — Live typography preview, Dark / Light / System theme switcher, reading font selector, font size & line spacing sliders, verse number toggle, keep-screen-awake, ambient glass motion toggle, and **local Bible translation importer** (`.json`, `.tsv`, `.txt`).

## Offline-First & Zero Hardcoded Scripture

- **No `INTERNET` permission** in `AndroidManifest.xml`.
- **Zero scripture hardcoded** in source code, resources, or tests.
- Database schema supports importing multiple translations later (see [`docs/IMPORT_FORMAT.md`](docs/IMPORT_FORMAT.md)).

## Architecture

- `domain/model` — Immutable domain models
- `domain/util` — `ReferenceParser`, `DailyVerseSelector`, `SearchTextFormatter`
- `data/local/db` — Room database (`SelahDatabase`), entities, FTS4 index, DAOs
- `data/local/datastore` — `UserPreferencesDataStore`
- `data/importer` — `TranslationFileParser` & transactional `TranslationImporter`
- `data/repository` — `BibleRepository`, `LibraryRepository`, `PreferencesRepository`
- `di` — Lightweight `AppContainer`
- `ui/theme` — Material 3 schemes, `GlassTokens`, typography
- `ui/components` — `AmbientGlassBackdrop`, `GlassSurface`, translucent buttons/chips/segmented controls, `GlassBottomBar`, `GlassEmptyState`, dialogs
- `ui/screens/{home,bible,search,library,settings}` — MVVM screen + `ViewModel` pairs

## Build & Test

Requires Android SDK 35 and JDK 17+.

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

Open `/home/antigravity/SelahBible` directly in Android Studio to run on an emulator or physical device.

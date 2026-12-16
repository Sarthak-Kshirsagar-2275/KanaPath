# KanaPath

An offline-first Japanese learning Android app built with Jetpack Compose and Material 3.

## Features
- **Guided Learning Path (12 Units / 27 Lessons):** Structured JLPT N5-aligned progression covering all Hiragana, Katakana basics & loanwords, greetings, food & drink, numbers & time, daily verbs, adjectives & shopping, directions, past tense, and starter Kanji.
- **Interactive Exercises:** Audio flashcards, grammar tips, multiple choice, word-bank sentence building, pair matching, and KanjiVG-validated finger-tracing drills with animated stroke-order previews.
- **Character Mastery:** Complete Hiragana, Katakana, and Starter Kanji grids with stroke-order hints, live shape validation, and per-character mastery tracking.
- **Practice Hub:** Mistakes review, mixed review, listening practice, and quick match — with no heart penalties.
- **Offline First & Adaptive:** Local persistence via Jetpack DataStore Preferences, `SavedStateHandle` mid-lesson recovery, JSON progress export/import, configurable daily XP goals, adaptive phone/tablet navigation (`NavigationBar` / `NavigationRail`), and native Japanese Text-to-Speech with synthesized PCM audio fallback.

## Tech Stack
- Kotlin + Jetpack Compose (Material 3)
- Manual DI (`AppContainer`), Lifecycle ViewModels + `SavedStateHandle` + `StateFlow`
- Jetpack DataStore Preferences & JSON-driven curriculum assets
- Target SDK 36 (Android 16) / Min SDK 26

## Build & Test
```bash
./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin
```

## Open-Data Attributions
- **Stroke-Order Templates:** Generated from [KanjiVG](https://kanjivg.tagaini.net/) (CC-BY-SA 3.0) via `scripts/import_kanjivg.py`.
- **Vocabulary & Kanji Reference:** Structured using open JLPT N5 progression and [EDRDG](https://www.edrdg.org/) JMdict / KANJIDIC2 conventions.

## License
- **Source Code:** Licensed under the [MIT License](LICENSE).
- **Bundled KanjiVG Stroke Data (`app/src/main/assets/tracing/kanjivg_templates.json`):** Licensed under [CC-BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).

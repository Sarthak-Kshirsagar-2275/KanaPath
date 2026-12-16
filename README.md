# KanaPath

An offline-first Japanese learning Android app built with Jetpack Compose and Material 3.

## Features
- **Guided Learning Path (20 Units / 43 Lessons):** Structured JLPT N5 beginner progression covering all Hiragana (basic, dakuten, and yōon combos), Katakana & loanwords, greetings, food & drink, numbers & time, counters, particles (`は`/`が`/`を`/`に`/`で`/`から`/`まで`), `〜ます`/`〜ました`/`〜て`/`〜ている`/`〜たい`, mini reading dialogues, and starter N5 Kanji.
- **Interactive Exercises:** Audio flashcards, grammar tips, multiple choice, word-bank sentence building, pair matching, speaker-bubble reading dialogues, and KanjiVG-validated finger-tracing drills with animated stroke-order previews.
- **Character Mastery:** Complete Hiragana (Basic, Dakuten, Combo), Katakana (Basic, Dakuten, Combo), and Starter Kanji grids with stroke-order hints, live shape validation, and per-character mastery tracking.
- **Practice Hub:** True Leitner Spaced Repetition (SRS), mistakes review, mixed review, listening practice, and quick match — with no heart penalties.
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

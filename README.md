# KanaPath

An offline-first Japanese learning Android app built with Jetpack Compose and Material 3.

## Features
- **Guided Learning Path:** Structured units covering Hiragana, Katakana, essential greetings, food & drink, introductions, and starter Kanji.
- **Interactive Exercises:** Audio flashcards, grammar tips, multiple choice, word-bank sentence building, pair matching, and finger-tracing drills.
- **Character Mastery:** Complete Hiragana, Katakana, and Starter Kanji grids with stroke-order hints, animated previews, and per-character mastery tracking.
- **Practice Hub:** Mistakes review, mixed review, listening practice, and quick match — with no heart penalties.
- **Offline First:** Local persistence via Jetpack DataStore Preferences, JSON progress export/import, and native Japanese Text-to-Speech with synthesized audio fallback.

## Tech Stack
- Kotlin + Jetpack Compose (Material 3)
- Lifecycle ViewModels + `SavedStateHandle` + `StateFlow`
- Jetpack DataStore Preferences
- Target SDK 36 (Android 16) / Min SDK 26

## Build & Test
```bash
./gradlew testDebugUnitTest assembleDebug
```

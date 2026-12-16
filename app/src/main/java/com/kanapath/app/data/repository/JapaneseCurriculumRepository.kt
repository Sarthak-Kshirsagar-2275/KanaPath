package com.kanapath.app.data.repository

import com.kanapath.app.data.curriculum.CharacterCatalog
import com.kanapath.app.data.curriculum.CharacterTileItem
import com.kanapath.app.data.curriculum.CurriculumJsonLoader
import com.kanapath.app.data.curriculum.Unit4To6Curriculum
import com.kanapath.app.data.model.ChoiceCardOption
import com.kanapath.app.data.model.CurriculumUnit
import com.kanapath.app.data.model.Exercise
import com.kanapath.app.data.model.GuidebookPhrase
import com.kanapath.app.data.model.GuidebookTip
import com.kanapath.app.data.model.Lesson
import com.kanapath.app.data.model.LessonIconType
import com.kanapath.app.data.model.MatchPair
import com.kanapath.app.data.model.WordTile
import com.kanapath.app.ui.theme.GlacierBlue
import com.kanapath.app.ui.theme.GlacierBlueShadow
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupBlueShadow
import com.kanapath.app.ui.theme.PiplupCobalt
import com.kanapath.app.ui.theme.PiplupCobaltShadow

/**
 * Complete offline beginner Japanese curriculum across 6 Units (15 lessons):
 * Unit 1: Hiragana & Greetings
 * Unit 2: Food & Drink
 * Unit 3: Introductions
 * Unit 4: S & T Hiragana
 * Unit 5: Katakana & Café Loanwords
 * Unit 6: Numbers & Nature Kanji
 */
object JapaneseCurriculumRepository {

    val hiraganaGrid: List<List<CharacterTileItem?>> = CharacterCatalog.hiraganaGrid
    val katakanaGrid: List<List<CharacterTileItem?>> = CharacterCatalog.katakanaGrid
    val starterKanjiGrid: List<List<CharacterTileItem?>> = CharacterCatalog.starterKanjiGrid

    val units: List<CurriculumUnit> by lazy {
        listOf(
            buildUnit1HiraganaAndGreetings(),
            buildUnit2FoodAndDrink(),
            buildUnit3Introductions()
        ) + Unit4To6Curriculum.buildUnits() + CurriculumJsonLoader.getExtendedUnits()
    }

    val allLessons: List<Lesson> by lazy { units.flatMap { it.lessons } }

    val allExercisesById: Map<String, Exercise> by lazy {
        allLessons
            .flatMap { it.exercises }
            .associateBy { it.id }
    }

    fun getLessonById(lessonId: String): Lesson? = allLessons.find { it.id == lessonId }

    fun getNextLessonId(completedLessonId: String): String? {
        val index = allLessons.indexOfFirst { it.id == completedLessonId }
        return if (index in 0 until allLessons.lastIndex) {
            allLessons[index + 1].id
        } else {
            null
        }
    }

    fun getExercisesForMistakes(mistakeIds: Set<String>): List<Exercise> =
        mistakeIds.mapNotNull { allExercisesById[it] }
            .shuffled()
            .take(8)

    fun getDueSrsExercises(dueIds: List<String>): List<Exercise> =
        dueIds.mapNotNull { allExercisesById[it] }
            .take(8)

    fun getMixedReviewExercises(): List<Exercise> = allLessons
        .flatMap { it.exercises }
        .filter { it !is Exercise.AudioFlashcard && it !is Exercise.GrammarTip }
        .shuffled()
        .take(6)

    fun getListeningExercises(): List<Exercise> = allLessons
        .flatMap { it.exercises }
        .filter { ex ->
            (ex is Exercise.MultipleChoice && ex.promptAudio != null) ||
                (ex is Exercise.WordBank && ex.audioText != null)
        }
        .shuffled()
        .take(5)

    fun getSpeedMatchExercises(): List<Exercise> = allLessons
        .flatMap { it.exercises }
        .filterIsInstance<Exercise.PairMatching>()
        .shuffled()
        .take(3)

    fun getCharacterDrillExercises(
        scriptTab: Int = 0,
        charMastery: Map<String, Int> = emptyMap()
    ): List<Exercise> {
        val pool = when (scriptTab) {
            1 -> CharacterCatalog.katakanaItems
            2 -> CharacterCatalog.starterKanjiItems
            else -> CharacterCatalog.hiraganaItems
        }
        val prioritized = pool.sortedBy { charMastery[it.glyph] ?: 0 }
        val focusChars = (prioritized.take(8).shuffled().take(5))
        if (focusChars.size < 4) {
            return allLessons
                .flatMap { it.exercises }
                .filter { it is Exercise.CharacterTracing || it is Exercise.PairMatching }
                .take(4)
        }

        val tracing1 = Exercise.CharacterTracing(
            id = "drill_trace_${focusChars[0].glyph}",
            prompt = "Trace '${focusChars[0].romaji}'",
            character = focusChars[0].glyph,
            romaji = focusChars[0].romaji,
            strokes = focusChars[0].strokes,
            strokeHint = focusChars[0].strokeHint
        )
        val mcOptions = focusChars.take(4).shuffled().map { item ->
            ChoiceCardOption(
                id = item.glyph,
                japanese = item.glyph,
                furigana = item.speakText,
                romaji = item.meaning ?: item.romaji,
                emoji = if (scriptTab == 2) "漢" else "あ"
            )
        }
        val mcTarget = focusChars[1]
        val recognition = Exercise.MultipleChoice(
            id = "drill_mc_${mcTarget.glyph}",
            prompt = if (scriptTab == 2) {
                "Which kanji means '${mcTarget.meaning ?: mcTarget.romaji}'?"
            } else {
                "Which character sounds like '${mcTarget.romaji}'?"
            },
            targetDisplay = mcTarget.meaning ?: mcTarget.romaji,
            promptAudio = mcTarget.speakText,
            options = mcOptions,
            correctId = mcTarget.glyph,
            solutionText = "${mcTarget.glyph} (${mcTarget.meaning ?: mcTarget.romaji})",
            hideOptionSubtext = true
        )
        val pairs = focusChars.take(4).map { item ->
            MatchPair(
                id = "drill_pair_${item.glyph}",
                japanese = item.glyph,
                meaning = item.meaning ?: item.romaji
            )
        }
        val matching = Exercise.PairMatching(
            id = "drill_match_${scriptTab}_${focusChars.first().glyph}",
            prompt = "Match each character",
            pairs = pairs,
            rightShuffledIds = pairs.map { it.id }.shuffled()
        )
        val tracing2 = Exercise.CharacterTracing(
            id = "drill_trace_${focusChars[2].glyph}",
            prompt = "Trace '${focusChars[2].romaji}'",
            character = focusChars[2].glyph,
            romaji = focusChars[2].romaji,
            strokes = focusChars[2].strokes,
            strokeHint = focusChars[2].strokeHint
        )
        return listOf(tracing1, recognition, matching, tracing2)
    }

    // -------------------------------------------------------------------------
    // UNIT 1: HIRAGANA & GREETINGS
    // -------------------------------------------------------------------------
    private fun buildUnit1HiraganaAndGreetings(): CurriculumUnit = CurriculumUnit(
        id = 1,
        unitLabel = "Unit 1",
        title = "Hiragana & Greetings",
        jpSubtitle = "ひらがな と あいさつ",
        bannerColor = PiplupBlue,
        shadowColor = PiplupBlueShadow,
        tips = listOf(
            GuidebookTip(
                title = "The five pure Japanese vowels",
                explanation = "Every Japanese vowel has one consistent sound: あ (ah), い (ee), う (oo), え (eh), お (oh).",
                exampleJp = "あ・い・う・え・お",
                exampleRomaji = "a · i · u · e · o",
                exampleEn = "The 5 Hiragana vowels"
            ),
            GuidebookTip(
                title = "Everyday polite greetings",
                explanation = "Use おはよう in the morning, こんにちは during the day, and すみません for 'excuse me' or 'sorry'.",
                exampleJp = "こんにちは、ありがとう",
                exampleRomaji = "konnichiwa, arigatou",
                exampleEn = "Hello, thank you"
            )
        ),
        phrases = listOf(
            GuidebookPhrase("こんにちは", "konnichiwa", "Hello"),
            GuidebookPhrase("おはよう", "ohayou", "Good morning"),
            GuidebookPhrase("ありがとう", "arigatou", "Thank you"),
            GuidebookPhrase("すみません", "sumimasen", "Excuse me / Sorry")
        ),
        lessons = listOf(
            // Lesson 1.1: Vowels あ・い・う・え・お (7 exercises)
            Lesson(
                id = "u1_l1",
                unitId = 1,
                orderIndex = 1,
                title = "Hiragana Vowels",
                jpSubtitle = "あ・い・う・え・お",
                iconType = LessonIconType.STAR,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u1_l1_e1",
                        prompt = "Meet a new character",
                        japanese = "あ",
                        reading = "あ",
                        romaji = "a",
                        meaning = "Pronounced 'ah' as in father",
                        audioText = "あ",
                        note = "Tap the speaker to hear it clearly.",
                        emoji = "🔤"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u1_l1_e2",
                        prompt = "Meet two more vowels",
                        japanese = "い・う",
                        reading = "い (i) · う (u)",
                        romaji = "i · u",
                        meaning = "い = 'ee' (meet) · う = 'oo' (food)",
                        audioText = "い、う",
                        note = "Together, あい (ai) means love!",
                        emoji = "🎵"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u1_l1_e3",
                        prompt = "Finish the vowel row",
                        japanese = "え・お",
                        reading = "え (e) · お (o)",
                        romaji = "e · o",
                        meaning = "え = 'eh' (pet) · お = 'oh' (go)",
                        audioText = "え、お",
                        note = "Now you know all five Japanese vowels.",
                        emoji = "✨"
                    ),
                    Exercise.MultipleChoice(
                        id = "u1_l1_e4",
                        prompt = "Which character sounds like 'o'?",
                        targetDisplay = "o",
                        promptAudio = "お",
                        options = listOf(
                            ChoiceCardOption("a", "あ", "あ", "a", "1️⃣"),
                            ChoiceCardOption("i", "い", "い", "i", "2️⃣"),
                            ChoiceCardOption("u", "う", "う", "u", "3️⃣"),
                            ChoiceCardOption("o", "お", "お", "o", "4️⃣")
                        ),
                        correctId = "o",
                        solutionText = "お (o)",
                        hideOptionSubtext = true
                    ),
                    Exercise.CharacterTracing(
                        id = "u1_l1_e5",
                        prompt = "Trace the character",
                        character = "あ",
                        romaji = "a",
                        strokes = 3,
                        strokeHint = "1. Horizontal bar → 2. Curved spine → 3. Sweeping loop"
                    ),
                    Exercise.PairMatching(
                        id = "u1_l1_e6",
                        prompt = "Tap the matching pairs",
                        pairs = listOf(
                            MatchPair("p_a", "あ", "a"),
                            MatchPair("p_i", "い", "i"),
                            MatchPair("p_u", "う", "u"),
                            MatchPair("p_e", "え", "e"),
                            MatchPair("p_o", "お", "o")
                        ),
                        rightShuffledIds = listOf("p_u", "p_a", "p_o", "p_i", "p_e")
                    ),
                    Exercise.WordBank(
                        id = "u1_l1_e7",
                        prompt = "Build the Japanese word",
                        sourceText = "blue",
                        sourceSubtext = "aoi",
                        audioText = "あおい",
                        bankWords = listOf(
                            WordTile("w_i", "い", "i", "い"),
                            WordTile("w_a", "あ", "a", "あ"),
                            WordTile("w_u", "う", "u", "う"),
                            WordTile("w_o", "お", "o", "お"),
                            WordTile("w_e", "え", "e", "え")
                        ),
                        correctOrderIds = listOf("w_a", "w_o", "w_i"),
                        solutionText = "あおい (aoi · blue)"
                    )
                )
            ),

            // Lesson 1.2: K-row か・き・く・け・こ (7 exercises)
            Lesson(
                id = "u1_l2",
                unitId = 1,
                orderIndex = 2,
                title = "K-Row Hiragana",
                jpSubtitle = "か・き・く・け・こ",
                iconType = LessonIconType.BOOK,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u1_l2_e1",
                        prompt = "Meet the K-row",
                        japanese = "か・き・く",
                        reading = "か (ka) · き (ki) · く (ku)",
                        romaji = "ka · ki · ku",
                        meaning = "Add a crisp 'k' before each vowel",
                        audioText = "か、き、く",
                        note = "か (ka) looks like a kite catching wind.",
                        emoji = "🪁"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u1_l2_e2",
                        prompt = "Complete the K-row",
                        japanese = "け・こ",
                        reading = "け (ke) · こ (ko)",
                        romaji = "ke · ko",
                        meaning = "け (ke) · こ (ko)",
                        audioText = "け、こ",
                        note = "こ (ko) looks like two smiling horizontal strokes.",
                        emoji = "❄️"
                    ),
                    Exercise.MultipleChoice(
                        id = "u1_l2_e3",
                        prompt = "Select the matching character",
                        targetDisplay = "ki",
                        promptAudio = "き",
                        options = listOf(
                            ChoiceCardOption("ka", "か", "か", "ka", "🔹"),
                            ChoiceCardOption("ki", "き", "き", "ki", "🔑"),
                            ChoiceCardOption("ku", "く", "く", "ku", "🔹"),
                            ChoiceCardOption("ko", "こ", "こ", "ko", "🔹")
                        ),
                        correctId = "ki",
                        solutionText = "き (ki)",
                        hideOptionSubtext = true
                    ),
                    Exercise.CharacterTracing(
                        id = "u1_l2_e4",
                        prompt = "Trace the character",
                        character = "か",
                        romaji = "ka",
                        strokes = 3,
                        strokeHint = "1. Curved hook → 2. Diagonal line → 3. Right tick"
                    ),
                    Exercise.PairMatching(
                        id = "u1_l2_e5",
                        prompt = "Match each K-row sound",
                        pairs = listOf(
                            MatchPair("p_ka", "か", "ka"),
                            MatchPair("p_ki", "き", "ki"),
                            MatchPair("p_ku", "く", "ku"),
                            MatchPair("p_ke", "け", "ke"),
                            MatchPair("p_ko", "こ", "ko")
                        ),
                        rightShuffledIds = listOf("p_ke", "p_ka", "p_ko", "p_ku", "p_ki")
                    ),
                    Exercise.WordBank(
                        id = "u1_l2_e6",
                        prompt = "Build the Japanese word",
                        sourceText = "station",
                        sourceSubtext = "eki",
                        audioText = "えき",
                        bankWords = listOf(
                            WordTile("w_ki", "き", "ki", "き"),
                            WordTile("w_e", "え", "e", "え"),
                            WordTile("w_ka", "か", "ka", "か"),
                            WordTile("w_ko", "こ", "ko", "こ")
                        ),
                        correctOrderIds = listOf("w_e", "w_ki"),
                        solutionText = "えき (eki · station)"
                    ),
                    Exercise.WordBank(
                        id = "u1_l2_e7",
                        prompt = "Translate to English",
                        sourceText = "あかい",
                        sourceSubtext = "akai",
                        audioText = "あかい",
                        bankWords = listOf(
                            WordTile("en_red", "red"),
                            WordTile("en_blue", "blue"),
                            WordTile("en_station", "station"),
                            WordTile("en_morning", "morning")
                        ),
                        correctOrderIds = listOf("en_red"),
                        solutionText = "red",
                        isReverseTranslation = true
                    )
                )
            ),

            // Lesson 1.3: Essential Greetings (8 exercises)
            Lesson(
                id = "u1_l3",
                unitId = 1,
                orderIndex = 3,
                title = "Essential Greetings",
                jpSubtitle = "こんにちは・ありがとう",
                iconType = LessonIconType.HEADPHONES,
                xpReward = 25,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u1_l3_e1",
                        prompt = "New greeting",
                        japanese = "こんにちは",
                        reading = "こんにちは",
                        romaji = "konnichiwa",
                        meaning = "Hello / Good afternoon",
                        audioText = "こんにちは",
                        note = "Used politely during the daytime.",
                        emoji = "👋"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u1_l3_e2",
                        prompt = "New greeting",
                        japanese = "おはよう",
                        reading = "おはよう",
                        romaji = "ohayou",
                        meaning = "Good morning",
                        audioText = "おはよう",
                        note = "Add ございます to make it extra polite.",
                        emoji = "☀️"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u1_l3_e3",
                        prompt = "Polite essentials",
                        japanese = "ありがとう・すみません",
                        reading = "ありがとう · すみません",
                        romaji = "arigatou · sumimasen",
                        meaning = "Thank you · Excuse me / Sorry",
                        audioText = "ありがとう。すみません。",
                        note = "Two phrases you'll use every single day in Japan.",
                        emoji = "🙏"
                    ),
                    Exercise.MultipleChoice(
                        id = "u1_l3_e4",
                        prompt = "How do you say 'Thank you'?",
                        targetDisplay = "Thank you",
                        promptAudio = "ありがとう",
                        options = listOf(
                            ChoiceCardOption("konnichiwa", "こんにちは", "こんにちは", "konnichiwa", "👋"),
                            ChoiceCardOption("arigatou", "ありがとう", "ありがとう", "arigatou", "🙏"),
                            ChoiceCardOption("sumimasen", "すみません", "すみません", "sumimasen", "🙇"),
                            ChoiceCardOption("ohayou", "おはよう", "おはよう", "ohayou", "☀️")
                        ),
                        correctId = "arigatou",
                        solutionText = "ありがとう (arigatou)"
                    ),
                    Exercise.MultipleChoice(
                        id = "u1_l3_e5",
                        prompt = "Which phrase means 'Excuse me'?",
                        targetDisplay = "Excuse me",
                        promptAudio = "すみません",
                        options = listOf(
                            ChoiceCardOption("ohayou", "おはよう", "おはよう", "ohayou", "☀️"),
                            ChoiceCardOption("arigatou", "ありがとう", "ありがとう", "arigatou", "🙏"),
                            ChoiceCardOption("sumimasen", "すみません", "すみません", "sumimasen", "🙇"),
                            ChoiceCardOption("konnichiwa", "こんにちは", "こんにちは", "konnichiwa", "👋")
                        ),
                        correctId = "sumimasen",
                        solutionText = "すみません (sumimasen)"
                    ),
                    Exercise.PairMatching(
                        id = "u1_l3_e6",
                        prompt = "Match each greeting",
                        pairs = listOf(
                            MatchPair("p_hello", "こんにちは", "Hello"),
                            MatchPair("p_thanks", "ありがとう", "Thank you"),
                            MatchPair("p_sorry", "すみません", "Excuse me"),
                            MatchPair("p_morning", "おはよう", "Good morning")
                        ),
                        rightShuffledIds = listOf("p_sorry", "p_hello", "p_morning", "p_thanks")
                    ),
                    Exercise.WordBank(
                        id = "u1_l3_e7",
                        prompt = "Translate to Japanese",
                        sourceText = "Hello, thank you.",
                        audioText = "こんにちは、ありがとう",
                        bankWords = listOf(
                            WordTile("w_arigatou", "ありがとう", "arigatou", "ありがとう"),
                            WordTile("w_konnichiwa", "こんにちは", "konnichiwa", "こんにちは"),
                            WordTile("w_ohayou", "おはよう", "ohayou", "おはよう"),
                            WordTile("w_sumimasen", "すみません", "sumimasen", "すみません")
                        ),
                        correctOrderIds = listOf("w_konnichiwa", "w_arigatou"),
                        solutionText = "こんにちは ありがとう"
                    ),
                    Exercise.WordBank(
                        id = "u1_l3_e8",
                        prompt = "Translate to English",
                        sourceText = "すみません、おはよう",
                        sourceSubtext = "sumimasen, ohayou",
                        audioText = "すみません、おはよう",
                        bankWords = listOf(
                            WordTile("en_good_morning", "good morning"),
                            WordTile("en_excuse_me", "Excuse me"),
                            WordTile("en_thank_you", "thank you"),
                            WordTile("en_hello", "hello")
                        ),
                        correctOrderIds = listOf("en_excuse_me", "en_good_morning"),
                        solutionText = "Excuse me, good morning",
                        isReverseTranslation = true
                    )
                )
            )
        )
    )

    // -------------------------------------------------------------------------
    // UNIT 2: FOOD & DRINK
    // -------------------------------------------------------------------------
    private fun buildUnit2FoodAndDrink(): CurriculumUnit = CurriculumUnit(
        id = 2,
        unitLabel = "Unit 2",
        title = "Food & Drink",
        jpSubtitle = "たべもの と のみもの",
        bannerColor = PiplupCobalt,
        shadowColor = PiplupCobaltShadow,
        tips = listOf(
            GuidebookTip(
                title = "Polite statements with です (desu)",
                explanation = "Place です at the end of a noun to say 'It is ...' politely.",
                exampleJp = "おちゃ です。",
                exampleRomaji = "ocha desu.",
                exampleEn = "It is green tea."
            ),
            GuidebookTip(
                title = "Object particle を (o)",
                explanation = "Place を right after the food or drink you are asking for, eating, or drinking.",
                exampleJp = "水 を ください。",
                exampleRomaji = "mizu o kudasai.",
                exampleEn = "Water, please."
            )
        ),
        phrases = listOf(
            GuidebookPhrase("水 です", "mizu desu", "It is water"),
            GuidebookPhrase("お茶 を ください", "ocha o kudasai", "Green tea, please"),
            GuidebookPhrase("ご飯 を 食べます", "gohan o tabemasu", "I eat rice"),
            GuidebookPhrase("寿司 を ください", "sushi o kudasai", "Sushi, please")
        ),
        lessons = listOf(
            // Lesson 2.1: Drinks & です (7 exercises)
            Lesson(
                id = "u2_l1",
                unitId = 2,
                orderIndex = 4,
                title = "Water & Green Tea",
                jpSubtitle = "水・お茶・です",
                iconType = LessonIconType.RESTAURANT,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u2_l1_e1",
                        prompt = "New word",
                        japanese = "水",
                        reading = "みず",
                        romaji = "mizu",
                        meaning = "Water",
                        audioText = "みず",
                        note = "The kanji 水 looks like flowing splashes of water.",
                        emoji = "💧"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u2_l1_e2",
                        prompt = "New word",
                        japanese = "お茶",
                        reading = "おちゃ",
                        romaji = "ocha",
                        meaning = "Green tea",
                        audioText = "おちゃ",
                        note = "The お at the front adds a polite touch.",
                        emoji = "🍵"
                    ),
                    Exercise.GrammarTip(
                        id = "u2_l1_e3",
                        prompt = "Grammar tip",
                        headline = "End sentences politely with です",
                        explanation = "Add です (desu) after a noun to say 'It is [noun]'. The final 'u' is very soft, sounding like 'dess'.",
                        highlightSymbol = "です",
                        exampleJp = "水 です。",
                        exampleRomaji = "Mizu desu.",
                        exampleEn = "It is water."
                    ),
                    Exercise.MultipleChoice(
                        id = "u2_l1_e4",
                        prompt = "Select the word for 'Water'",
                        targetDisplay = "Water",
                        promptAudio = "みず",
                        options = listOf(
                            ChoiceCardOption("mizu", "水", "みず", "mizu", "💧"),
                            ChoiceCardOption("ocha", "お茶", "おちゃ", "ocha", "🍵"),
                            ChoiceCardOption("gohan", "ご飯", "ごはん", "gohan", "🍚"),
                            ChoiceCardOption("sushi", "寿司", "すし", "sushi", "🍣")
                        ),
                        correctId = "mizu",
                        solutionText = "水 (みず · mizu)"
                    ),
                    Exercise.CharacterTracing(
                        id = "u2_l1_e5",
                        prompt = "Trace the kanji for water",
                        character = "水",
                        romaji = "mizu",
                        strokes = 4,
                        strokeHint = "1. Center spine → 2. Left wing → 3. Top right → 4. Lower right"
                    ),
                    Exercise.WordBank(
                        id = "u2_l1_e6",
                        prompt = "Translate to Japanese",
                        sourceText = "It is green tea.",
                        audioText = "おちゃ です",
                        bankWords = listOf(
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_ocha", "お茶", "ocha", "おちゃ"),
                            WordTile("w_mizu", "水", "mizu", "みず"),
                            WordTile("w_o", "を", "o", "を")
                        ),
                        correctOrderIds = listOf("w_ocha", "w_desu"),
                        solutionText = "お茶 です"
                    ),
                    Exercise.WordBank(
                        id = "u2_l1_e7",
                        prompt = "Translate to English",
                        sourceText = "水 です。",
                        sourceSubtext = "mizu desu.",
                        audioText = "みず です",
                        bankWords = listOf(
                            WordTile("en_water", "water"),
                            WordTile("en_it_is", "It is"),
                            WordTile("en_tea", "green tea"),
                            WordTile("en_please", "please")
                        ),
                        correctOrderIds = listOf("en_it_is", "en_water"),
                        solutionText = "It is water",
                        isReverseTranslation = true
                    )
                )
            ),

            // Lesson 2.2: Rice & Sushi (7 exercises)
            Lesson(
                id = "u2_l2",
                unitId = 2,
                orderIndex = 5,
                title = "Rice & Sushi",
                jpSubtitle = "ご飯・寿司",
                iconType = LessonIconType.STAR,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u2_l2_e1",
                        prompt = "New word",
                        japanese = "ご飯",
                        reading = "ごはん",
                        romaji = "gohan",
                        meaning = "Rice / Meal",
                        audioText = "ごはん",
                        note = "Used for both cooked rice and a meal in general.",
                        emoji = "🍚"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u2_l2_e2",
                        prompt = "New word",
                        japanese = "寿司",
                        reading = "すし",
                        romaji = "sushi",
                        meaning = "Sushi",
                        audioText = "すし",
                        note = "You'll also see it written politely as お寿司 (osushi).",
                        emoji = "🍣"
                    ),
                    Exercise.MultipleChoice(
                        id = "u2_l2_e3",
                        prompt = "Which one means 'Rice'?",
                        targetDisplay = "Rice",
                        promptAudio = "ごはん",
                        options = listOf(
                            ChoiceCardOption("sushi", "寿司", "すし", "sushi", "🍣"),
                            ChoiceCardOption("gohan", "ご飯", "ごはん", "gohan", "🍚"),
                            ChoiceCardOption("mizu", "水", "みず", "mizu", "💧"),
                            ChoiceCardOption("ocha", "お茶", "おちゃ", "ocha", "🍵")
                        ),
                        correctId = "gohan",
                        solutionText = "ご飯 (ごはん · gohan)"
                    ),
                    Exercise.PairMatching(
                        id = "u2_l2_e4",
                        prompt = "Match the foods and drinks",
                        pairs = listOf(
                            MatchPair("p_mizu", "水", "Water"),
                            MatchPair("p_ocha", "お茶", "Green tea"),
                            MatchPair("p_gohan", "ご飯", "Rice"),
                            MatchPair("p_sushi", "寿司", "Sushi")
                        ),
                        rightShuffledIds = listOf("p_gohan", "p_mizu", "p_sushi", "p_ocha")
                    ),
                    Exercise.WordBank(
                        id = "u2_l2_e5",
                        prompt = "Translate to Japanese",
                        sourceText = "It is sushi.",
                        audioText = "すし です",
                        bankWords = listOf(
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_gohan", "ご飯", "gohan", "ごはん"),
                            WordTile("w_sushi", "寿司", "sushi", "すし"),
                            WordTile("w_ocha", "お茶", "ocha", "おちゃ")
                        ),
                        correctOrderIds = listOf("w_sushi", "w_desu"),
                        solutionText = "寿司 です"
                    ),
                    Exercise.WordBank(
                        id = "u2_l2_e6",
                        prompt = "Translate to Japanese",
                        sourceText = "It is rice.",
                        audioText = "ごはん です",
                        bankWords = listOf(
                            WordTile("w_gohan", "ご飯", "gohan", "ごはん"),
                            WordTile("w_mizu", "水", "mizu", "みず"),
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_sushi", "寿司", "sushi", "すし")
                        ),
                        correctOrderIds = listOf("w_gohan", "w_desu"),
                        solutionText = "ご飯 です"
                    ),
                    Exercise.WordBank(
                        id = "u2_l2_e7",
                        prompt = "Translate to English",
                        sourceText = "寿司 と お茶 です。",
                        sourceSubtext = "sushi to ocha desu.",
                        audioText = "すし と おちゃ です",
                        bankWords = listOf(
                            WordTile("en_tea", "green tea"),
                            WordTile("en_and", "and"),
                            WordTile("en_sushi", "Sushi"),
                            WordTile("en_rice", "rice")
                        ),
                        correctOrderIds = listOf("en_sushi", "en_and", "en_tea"),
                        solutionText = "Sushi and green tea",
                        isReverseTranslation = true
                    )
                )
            ),

            // Lesson 2.3: Ordering with を & です (8 exercises)
            Lesson(
                id = "u2_l3",
                unitId = 2,
                orderIndex = 6,
                title = "Ordering with を",
                jpSubtitle = "を・ください・です",
                iconType = LessonIconType.TROPHY,
                xpReward = 25,
                exercises = listOf(
                    Exercise.GrammarTip(
                        id = "u2_l3_e1",
                        prompt = "Grammar tip",
                        headline = "Use を to mark what you want",
                        explanation = "The particle を (pronounced 'o') connects an item directly to an action like ください (please give me).",
                        highlightSymbol = "を",
                        exampleJp = "水 を ください。",
                        exampleRomaji = "Mizu o kudasai.",
                        exampleEn = "Water, please."
                    ),
                    Exercise.AudioFlashcard(
                        id = "u2_l3_e2",
                        prompt = "Useful phrase",
                        japanese = "ください",
                        reading = "ください",
                        romaji = "kudasai",
                        meaning = "Please give me",
                        audioText = "ください",
                        note = "Put [Item] + を + ください to order anything politely!",
                        emoji = "🍽️"
                    ),
                    Exercise.MultipleChoice(
                        id = "u2_l3_e3",
                        prompt = "Which particle marks the object in '水 ___ ください'?",
                        targetDisplay = "水 ___ ください",
                        promptAudio = "みず を ください",
                        options = listOf(
                            ChoiceCardOption("o", "を", "を", "o", "✨"),
                            ChoiceCardOption("desu", "です", "です", "desu", "🔹"),
                            ChoiceCardOption("ka", "か", "か", "ka", "❓"),
                            ChoiceCardOption("a", "あ", "あ", "a", "🔹")
                        ),
                        correctId = "o",
                        solutionText = "を (o)"
                    ),
                    Exercise.WordBank(
                        id = "u2_l3_e4",
                        prompt = "Translate to Japanese",
                        sourceText = "Water, please.",
                        audioText = "みず を ください",
                        bankWords = listOf(
                            WordTile("w_kudasai", "ください", "kudasai", "ください"),
                            WordTile("w_mizu", "水", "mizu", "みず"),
                            WordTile("w_o", "を", "o", "を"),
                            WordTile("w_desu", "です", "desu", "です")
                        ),
                        correctOrderIds = listOf("w_mizu", "w_o", "w_kudasai"),
                        solutionText = "水 を ください"
                    ),
                    Exercise.WordBank(
                        id = "u2_l3_e5",
                        prompt = "Translate to Japanese",
                        sourceText = "Sushi, please.",
                        audioText = "すし を ください",
                        bankWords = listOf(
                            WordTile("w_o", "を", "o", "を"),
                            WordTile("w_sushi", "寿司", "sushi", "すし"),
                            WordTile("w_gohan", "ご飯", "gohan", "ごはん"),
                            WordTile("w_kudasai", "ください", "kudasai", "ください")
                        ),
                        correctOrderIds = listOf("w_sushi", "w_o", "w_kudasai"),
                        solutionText = "寿司 を ください"
                    ),
                    Exercise.PairMatching(
                        id = "u2_l3_e6",
                        prompt = "Match the café phrases",
                        pairs = listOf(
                            MatchPair("p_mizu_o", "水 を ください", "Water, please"),
                            MatchPair("p_ocha_o", "お茶 を ください", "Green tea, please"),
                            MatchPair("p_gohan_d", "ご飯 です", "It is rice"),
                            MatchPair("p_thanks", "ありがとう", "Thank you")
                        ),
                        rightShuffledIds = listOf("p_gohan_d", "p_thanks", "p_mizu_o", "p_ocha_o")
                    ),
                    Exercise.WordBank(
                        id = "u2_l3_e7",
                        prompt = "Translate to English",
                        sourceText = "お茶 を ください。",
                        sourceSubtext = "ocha o kudasai.",
                        audioText = "おちゃ を ください",
                        bankWords = listOf(
                            WordTile("en_please", "please"),
                            WordTile("en_tea", "Green tea"),
                            WordTile("en_water", "Water"),
                            WordTile("en_sushi", "Sushi")
                        ),
                        correctOrderIds = listOf("en_tea", "en_please"),
                        solutionText = "Green tea, please",
                        isReverseTranslation = true
                    ),
                    Exercise.WordBank(
                        id = "u2_l3_e8",
                        prompt = "Translate to Japanese",
                        sourceText = "Excuse me, rice please.",
                        audioText = "すみません、ごはん を ください",
                        bankWords = listOf(
                            WordTile("w_o", "を", "o", "を"),
                            WordTile("w_sumimasen", "すみません", "sumimasen", "すみません"),
                            WordTile("w_kudasai", "ください", "kudasai", "ください"),
                            WordTile("w_gohan", "ご飯", "gohan", "ごはん"),
                            WordTile("w_desu", "です", "desu", "です")
                        ),
                        correctOrderIds = listOf("w_sumimasen", "w_gohan", "w_o", "w_kudasai"),
                        solutionText = "すみません ご飯 を ください"
                    )
                )
            )
        )
    )

    // -------------------------------------------------------------------------
    // UNIT 3: INTRODUCTIONS
    // -------------------------------------------------------------------------
    private fun buildUnit3Introductions(): CurriculumUnit = CurriculumUnit(
        id = 3,
        unitLabel = "Unit 3",
        title = "Introductions",
        jpSubtitle = "じこしょうかい",
        bannerColor = GlacierBlue,
        shadowColor = GlacierBlueShadow,
        tips = listOf(
            GuidebookTip(
                title = "Topic particle は is pronounced 'wa'",
                explanation = "Normally は sounds like 'ha', but when it marks the topic of a sentence (A は B です), always pronounce it 'wa'!",
                exampleJp = "私 は 学生 です。",
                exampleRomaji = "Watashi wa gakusei desu.",
                exampleEn = "I am a student."
            ),
            GuidebookTip(
                title = "Saying who you are",
                explanation = "Follow the simple pattern: 私 (I) + は (topic) + [role or nationality] + です.",
                exampleJp = "私 は 日本人 です。",
                exampleRomaji = "Watashi wa nihonjin desu.",
                exampleEn = "I am Japanese."
            )
        ),
        phrases = listOf(
            GuidebookPhrase("私 は 学生 です", "watashi wa gakusei desu", "I am a student"),
            GuidebookPhrase("私 は 先生 です", "watashi wa sensei desu", "I am a teacher"),
            GuidebookPhrase("私 は 日本人 です", "watashi wa nihonjin desu", "I am Japanese")
        ),
        lessons = listOf(
            // Lesson 3.1: Topic Particle は, 私, 日本人 (7 exercises)
            Lesson(
                id = "u3_l1",
                unitId = 3,
                orderIndex = 7,
                title = "Topic Particle は",
                jpSubtitle = "私・は・日本人",
                iconType = LessonIconType.PERSON,
                xpReward = 20,
                exercises = listOf(
                    Exercise.GrammarTip(
                        id = "u3_l1_e1",
                        prompt = "Grammar tip",
                        headline = "Why は is pronounced 'wa'",
                        explanation = "In hiragana, は is normally read 'ha'. However, when it acts as the topic particle linking a subject to its description, it is ALWAYS pronounced 'wa'!",
                        highlightSymbol = "は → wa",
                        exampleJp = "私 は 日本人 です。",
                        exampleRomaji = "Watashi wa nihonjin desu.",
                        exampleEn = "I am Japanese."
                    ),
                    Exercise.AudioFlashcard(
                        id = "u3_l1_e2",
                        prompt = "New word",
                        japanese = "私",
                        reading = "わたし",
                        romaji = "watashi",
                        meaning = "I / Me",
                        audioText = "わたし",
                        note = "Polite and neutral for everyone.",
                        emoji = "🙋"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u3_l1_e3",
                        prompt = "New word",
                        japanese = "日本人",
                        reading = "にほんじん",
                        romaji = "nihonjin",
                        meaning = "Japanese person",
                        audioText = "にほんじん",
                        note = "日本 (Japan) + 人 (person) = 日本人!",
                        emoji = "🇯🇵"
                    ),
                    Exercise.MultipleChoice(
                        id = "u3_l1_e4",
                        prompt = "How is は pronounced in '私 は 日本人 です'?",
                        targetDisplay = "私 は 日本人 です",
                        promptAudio = "わたし は にほんじん です",
                        options = listOf(
                            ChoiceCardOption("wa", "wa", "わ", "topic particle", "✨"),
                            ChoiceCardOption("ha", "ha", "は", "standard sound", "🔹"),
                            ChoiceCardOption("o", "o", "を", "object marker", "🔹"),
                            ChoiceCardOption("ka", "ka", "か", "question marker", "❓")
                        ),
                        correctId = "wa",
                        solutionText = "wa (topic particle は)",
                        hideOptionSubtext = true
                    ),
                    Exercise.WordBank(
                        id = "u3_l1_e5",
                        prompt = "Translate to Japanese",
                        sourceText = "I am Japanese.",
                        audioText = "わたし は にほんじん です",
                        bankWords = listOf(
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_wa", "は", "wa", "は"),
                            WordTile("w_watashi", "私", "watashi", "わたし"),
                            WordTile("w_nihonjin", "日本人", "nihonjin", "にほんじん"),
                            WordTile("w_o", "を", "o", "を")
                        ),
                        correctOrderIds = listOf("w_watashi", "w_wa", "w_nihonjin", "w_desu"),
                        solutionText = "私 は 日本人 です"
                    ),
                    Exercise.PairMatching(
                        id = "u3_l1_e6",
                        prompt = "Match the words",
                        pairs = listOf(
                            MatchPair("p_watashi", "私", "I / Me"),
                            MatchPair("p_nihonjin", "日本人", "Japanese"),
                            MatchPair("p_wa", "は", "Topic marker (wa)"),
                            MatchPair("p_desu", "です", "am / is")
                        ),
                        rightShuffledIds = listOf("p_desu", "p_watashi", "p_wa", "p_nihonjin")
                    ),
                    Exercise.WordBank(
                        id = "u3_l1_e7",
                        prompt = "Translate to English",
                        sourceText = "私 は 日本人 です。",
                        sourceSubtext = "watashi wa nihonjin desu.",
                        audioText = "わたし は にほんじん です",
                        bankWords = listOf(
                            WordTile("en_japanese", "Japanese"),
                            WordTile("en_am", "am"),
                            WordTile("en_i", "I"),
                            WordTile("en_student", "a student")
                        ),
                        correctOrderIds = listOf("en_i", "en_am", "en_japanese"),
                        solutionText = "I am Japanese",
                        isReverseTranslation = true
                    )
                )
            ),

            // Lesson 3.2: Student & Teacher (7 exercises)
            Lesson(
                id = "u3_l2",
                unitId = 3,
                orderIndex = 8,
                title = "Student & Teacher",
                jpSubtitle = "学生・先生",
                iconType = LessonIconType.BOOK,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u3_l2_e1",
                        prompt = "New word",
                        japanese = "学生",
                        reading = "がくせい",
                        romaji = "gakusei",
                        meaning = "Student",
                        audioText = "がくせい",
                        note = "Literally combines 'study' (学) + 'life' (生).",
                        emoji = "🎒"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u3_l2_e2",
                        prompt = "New word",
                        japanese = "先生",
                        reading = "せんせい",
                        romaji = "sensei",
                        meaning = "Teacher",
                        audioText = "せんせい",
                        note = "Used respectfully for teachers, instructors, and doctors.",
                        emoji = "👩‍🏫"
                    ),
                    Exercise.MultipleChoice(
                        id = "u3_l2_e3",
                        prompt = "Select the word for 'Student'",
                        targetDisplay = "Student",
                        promptAudio = "がくせい",
                        options = listOf(
                            ChoiceCardOption("gakusei", "学生", "がくせい", "gakusei", "🎒"),
                            ChoiceCardOption("sensei", "先生", "せんせい", "sensei", "👩‍🏫"),
                            ChoiceCardOption("nihonjin", "日本人", "にほんじん", "nihonjin", "🇯🇵"),
                            ChoiceCardOption("watashi", "私", "わたし", "watashi", "🙋")
                        ),
                        correctId = "gakusei",
                        solutionText = "学生 (がくせい · gakusei)"
                    ),
                    Exercise.PairMatching(
                        id = "u3_l2_e4",
                        prompt = "Tap the matching pairs",
                        pairs = listOf(
                            MatchPair("p_watashi", "私", "I"),
                            MatchPair("p_gakusei", "学生", "Student"),
                            MatchPair("p_sensei", "先生", "Teacher"),
                            MatchPair("p_nihonjin", "日本人", "Japanese person")
                        ),
                        rightShuffledIds = listOf("p_sensei", "p_nihonjin", "p_watashi", "p_gakusei")
                    ),
                    Exercise.WordBank(
                        id = "u3_l2_e5",
                        prompt = "Translate to Japanese",
                        sourceText = "I am a student.",
                        audioText = "わたし は がくせい です",
                        bankWords = listOf(
                            WordTile("w_gakusei", "学生", "gakusei", "がくせい"),
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_watashi", "私", "watashi", "わたし"),
                            WordTile("w_wa", "は", "wa", "は"),
                            WordTile("w_sensei", "先生", "sensei", "せんせい")
                        ),
                        correctOrderIds = listOf("w_watashi", "w_wa", "w_gakusei", "w_desu"),
                        solutionText = "私 は 学生 です"
                    ),
                    Exercise.WordBank(
                        id = "u3_l2_e6",
                        prompt = "Translate to Japanese",
                        sourceText = "I am a teacher.",
                        audioText = "わたし は せんせい です",
                        bankWords = listOf(
                            WordTile("w_wa", "は", "wa", "は"),
                            WordTile("w_sensei", "先生", "sensei", "せんせい"),
                            WordTile("w_watashi", "私", "watashi", "わたし"),
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_gakusei", "学生", "gakusei", "がくせい")
                        ),
                        correctOrderIds = listOf("w_watashi", "w_wa", "w_sensei", "w_desu"),
                        solutionText = "私 は 先生 です"
                    ),
                    Exercise.WordBank(
                        id = "u3_l2_e7",
                        prompt = "Translate to English",
                        sourceText = "私 は 先生 です。",
                        sourceSubtext = "watashi wa sensei desu.",
                        audioText = "わたし は せんせい です",
                        bankWords = listOf(
                            WordTile("en_teacher", "a teacher"),
                            WordTile("en_i", "I"),
                            WordTile("en_am", "am"),
                            WordTile("en_student", "a student")
                        ),
                        correctOrderIds = listOf("en_i", "en_am", "en_teacher"),
                        solutionText = "I am a teacher",
                        isReverseTranslation = true
                    )
                )
            ),

            // Lesson 3.3: Putting It All Together (8 exercises)
            Lesson(
                id = "u3_l3",
                unitId = 3,
                orderIndex = 9,
                title = "Unit 3 Review",
                jpSubtitle = "こんにちは、私 は...",
                iconType = LessonIconType.TROPHY,
                xpReward = 30,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u3_l3_e1",
                        prompt = "Full introduction",
                        japanese = "こんにちは、私 は 学生 です。",
                        reading = "こんにちは、わたし は がくせい です。",
                        romaji = "Konnichiwa, watashi wa gakusei desu.",
                        meaning = "Hello, I am a student.",
                        audioText = "こんにちは、わたし は がくせい です",
                        note = "Notice how は is pronounced 'wa' right after 私!",
                        emoji = "🎉"
                    ),
                    Exercise.MultipleChoice(
                        id = "u3_l3_e2",
                        prompt = "Which sentence means 'I am a teacher'?",
                        targetDisplay = "I am a teacher",
                        promptAudio = "わたし は せんせい です",
                        options = listOf(
                            ChoiceCardOption("s1", "私 は 先生 です", "わたし は せんせい です", "watashi wa sensei desu", "👩‍🏫"),
                            ChoiceCardOption("s2", "私 は 学生 です", "わたし は がくせい です", "watashi wa gakusei desu", "🎒"),
                            ChoiceCardOption("s3", "私 は 日本人 です", "わたし は にほんじん です", "watashi wa nihonjin desu", "🇯🇵"),
                            ChoiceCardOption("s4", "お茶 を ください", "おちゃ を ください", "ocha o kudasai", "🍵")
                        ),
                        correctId = "s1",
                        solutionText = "私 は 先生 です"
                    ),
                    Exercise.PairMatching(
                        id = "u3_l3_e3",
                        prompt = "Match the introduction vocabulary",
                        pairs = listOf(
                            MatchPair("p_hello", "こんにちは", "Hello"),
                            MatchPair("p_watashi", "私", "I"),
                            MatchPair("p_gakusei", "学生", "Student"),
                            MatchPair("p_sensei", "先生", "Teacher")
                        ),
                        rightShuffledIds = listOf("p_gakusei", "p_hello", "p_sensei", "p_watashi")
                    ),
                    Exercise.WordBank(
                        id = "u3_l3_e4",
                        prompt = "Translate to Japanese",
                        sourceText = "Hello, I am a student.",
                        audioText = "こんにちは、わたし は がくせい です",
                        bankWords = listOf(
                            WordTile("w_wa", "は", "wa", "は"),
                            WordTile("w_konnichiwa", "こんにちは", "konnichiwa", "こんにちは"),
                            WordTile("w_gakusei", "学生", "gakusei", "がくせい"),
                            WordTile("w_watashi", "私", "watashi", "わたし"),
                            WordTile("w_desu", "です", "desu", "です")
                        ),
                        correctOrderIds = listOf("w_konnichiwa", "w_watashi", "w_wa", "w_gakusei", "w_desu"),
                        solutionText = "こんにちは 私 は 学生 です"
                    ),
                    Exercise.WordBank(
                        id = "u3_l3_e5",
                        prompt = "Translate to Japanese",
                        sourceText = "Good morning, teacher.",
                        audioText = "おはよう、せんせい",
                        bankWords = listOf(
                            WordTile("w_sensei", "先生", "sensei", "せんせい"),
                            WordTile("w_ohayou", "おはよう", "ohayou", "おはよう"),
                            WordTile("w_gakusei", "学生", "gakusei", "がくせい"),
                            WordTile("w_arigatou", "ありがとう", "arigatou", "ありがとう")
                        ),
                        correctOrderIds = listOf("w_ohayou", "w_sensei"),
                        solutionText = "おはよう 先生"
                    ),
                    Exercise.WordBank(
                        id = "u3_l3_e6",
                        prompt = "Translate to English",
                        sourceText = "私 は 学生 です。",
                        sourceSubtext = "watashi wa gakusei desu.",
                        audioText = "わたし は がくせい です",
                        bankWords = listOf(
                            WordTile("en_student", "a student"),
                            WordTile("en_am", "am"),
                            WordTile("en_i", "I"),
                            WordTile("en_teacher", "a teacher")
                        ),
                        correctOrderIds = listOf("en_i", "en_am", "en_student"),
                        solutionText = "I am a student",
                        isReverseTranslation = true
                    ),
                    Exercise.WordBank(
                        id = "u3_l3_e7",
                        prompt = "Translate to English",
                        sourceText = "先生 は 日本人 です。",
                        sourceSubtext = "sensei wa nihonjin desu.",
                        audioText = "せんせい は にほんじん です",
                        bankWords = listOf(
                            WordTile("en_japanese", "Japanese"),
                            WordTile("en_is", "is"),
                            WordTile("en_teacher", "The teacher"),
                            WordTile("en_student", "The student")
                        ),
                        correctOrderIds = listOf("en_teacher", "en_is", "en_japanese"),
                        solutionText = "The teacher is Japanese",
                        isReverseTranslation = true
                    ),
                    Exercise.WordBank(
                        id = "u3_l3_e8",
                        prompt = "Translate to Japanese",
                        sourceText = "The student is Japanese.",
                        audioText = "がくせい は にほんじん です",
                        bankWords = listOf(
                            WordTile("w_nihonjin", "日本人", "nihonjin", "にほんじん"),
                            WordTile("w_gakusei", "学生", "gakusei", "がくせい"),
                            WordTile("w_desu", "です", "desu", "です"),
                            WordTile("w_wa", "は", "wa", "は"),
                            WordTile("w_sensei", "先生", "sensei", "せんせい")
                        ),
                        correctOrderIds = listOf("w_gakusei", "w_wa", "w_nihonjin", "w_desu"),
                        solutionText = "学生 は 日本人 です"
                    )
                )
            )
        )
    )
}

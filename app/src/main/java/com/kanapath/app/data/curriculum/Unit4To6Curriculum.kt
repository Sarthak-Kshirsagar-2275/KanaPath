package com.kanapath.app.data.curriculum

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
 * Units 4–6: S/T-Row Hiragana, Katakana Loanwords, and Numbers & Nature Kanji.
 */
object Unit4To6Curriculum {

    fun buildUnits(): List<CurriculumUnit> = listOf(
        buildUnit4STHiragana(),
        buildUnit5KatakanaLoanwords(),
        buildUnit6NumbersAndNatureKanji()
    )

    private fun buildUnit4STHiragana(): CurriculumUnit = CurriculumUnit(
        id = 4,
        unitLabel = "Unit 4",
        title = "S & T Hiragana",
        jpSubtitle = "さ・し・す・た・ち・つ",
        bannerColor = PiplupBlue,
        shadowColor = PiplupBlueShadow,
        tips = listOf(
            GuidebookTip(
                title = "Soft 'shi' and 'chi' sounds",
                explanation = "In Japanese, し is pronounced 'shi' (not 'si'), and ち is pronounced 'chi' (not 'ti').",
                exampleJp = "さしすせそ",
                exampleRomaji = "sa · shi · su · se · so",
                exampleEn = "The S-row Hiragana"
            ),
            GuidebookTip(
                title = "Small っ doubles the next consonant",
                explanation = "つ is 'tsu', and when written small (っ), it creates a brief pause before the next consonant.",
                exampleJp = "たちつてと",
                exampleRomaji = "ta · chi · tsu · te · to",
                exampleEn = "The T-row Hiragana"
            )
        ),
        phrases = listOf(
            GuidebookPhrase("しずか", "shizuka", "Quiet"),
            GuidebookPhrase("ともだち", "tomodachi", "Friend"),
            GuidebookPhrase("つくえ", "tsukue", "Desk")
        ),
        lessons = listOf(
            Lesson(
                id = "u4_l1",
                unitId = 4,
                orderIndex = 10,
                title = "S-Row Hiragana",
                jpSubtitle = "さ・し・す・せ・そ",
                iconType = LessonIconType.STAR,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u4_l1_e1",
                        prompt = "Meet the S-row",
                        japanese = "さ・し・す",
                        reading = "さ (sa) · し (shi) · す (su)",
                        romaji = "sa · shi · su",
                        meaning = "Notice し is 'shi', like 'she'",
                        audioText = "さ、し、す",
                        note = "し looks like a simple fishhook.",
                        emoji = "🎣"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u4_l1_e2",
                        prompt = "Complete the S-row",
                        japanese = "せ・そ",
                        reading = "せ (se) · そ (so)",
                        romaji = "se · so",
                        meaning = "せ (se) · そ (so)",
                        audioText = "せ、そ",
                        emoji = "🌊"
                    ),
                    Exercise.MultipleChoice(
                        id = "u4_l1_e3",
                        prompt = "Which character sounds like 'shi'?",
                        targetDisplay = "shi",
                        promptAudio = "し",
                        options = listOf(
                            ChoiceCardOption("sa", "さ", "さ", "sa", "🔹"),
                            ChoiceCardOption("shi", "し", "し", "shi", "🎣"),
                            ChoiceCardOption("su", "す", "す", "su", "🔹"),
                            ChoiceCardOption("so", "そ", "そ", "so", "🔹")
                        ),
                        correctId = "shi",
                        solutionText = "し (shi)",
                        hideOptionSubtext = true
                    ),
                    Exercise.CharacterTracing(
                        id = "u4_l1_e4",
                        prompt = "Trace 'shi'",
                        character = "し",
                        romaji = "shi",
                        strokes = 1,
                        strokeHint = "1. Straight down then curve up-right"
                    ),
                    Exercise.PairMatching(
                        id = "u4_l1_e5",
                        prompt = "Match the S-row sounds",
                        pairs = listOf(
                            MatchPair("p_sa", "さ", "sa"),
                            MatchPair("p_shi", "し", "shi"),
                            MatchPair("p_su", "す", "su"),
                            MatchPair("p_se", "せ", "se"),
                            MatchPair("p_so", "そ", "so")
                        ),
                        rightShuffledIds = listOf("p_su", "p_sa", "p_so", "p_shi", "p_se")
                    )
                )
            ),
            Lesson(
                id = "u4_l2",
                unitId = 4,
                orderIndex = 11,
                title = "T-Row Hiragana",
                jpSubtitle = "た・ち・つ・て・と",
                iconType = LessonIconType.BOOK,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u4_l2_e1",
                        prompt = "Meet the T-row",
                        japanese = "た・ち・つ",
                        reading = "た (ta) · ち (chi) · つ (tsu)",
                        romaji = "ta · chi · tsu",
                        meaning = "ち = 'chi' · つ = 'tsu'",
                        audioText = "た、ち、つ",
                        emoji = "🌊"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u4_l2_e2",
                        prompt = "Complete the T-row",
                        japanese = "て・と",
                        reading = "て (te) · と (to)",
                        romaji = "te · to",
                        meaning = "て (te) · と (to)",
                        audioText = "て、と",
                        emoji = "✋"
                    ),
                    Exercise.MultipleChoice(
                        id = "u4_l2_e3",
                        prompt = "Which character sounds like 'tsu'?",
                        targetDisplay = "tsu",
                        promptAudio = "つ",
                        options = listOf(
                            ChoiceCardOption("ta", "た", "た", "ta", "🔹"),
                            ChoiceCardOption("chi", "ち", "ち", "chi", "🔹"),
                            ChoiceCardOption("tsu", "つ", "つ", "tsu", "🌊"),
                            ChoiceCardOption("te", "て", "て", "te", "🔹")
                        ),
                        correctId = "tsu",
                        solutionText = "つ (tsu)",
                        hideOptionSubtext = true
                    ),
                    Exercise.CharacterTracing(
                        id = "u4_l2_e4",
                        prompt = "Trace 'te'",
                        character = "て",
                        romaji = "te",
                        strokes = 1,
                        strokeHint = "1. Top bar then smooth C-curve"
                    ),
                    Exercise.WordBank(
                        id = "u4_l2_e5",
                        prompt = "Build the Japanese word",
                        sourceText = "month / moon",
                        sourceSubtext = "tsuki",
                        audioText = "つき",
                        bankWords = listOf(
                            WordTile("w_ki", "き", "ki", "き"),
                            WordTile("w_tsu", "つ", "tsu", "つ"),
                            WordTile("w_chi", "ち", "chi", "ち"),
                            WordTile("w_te", "て", "te", "て")
                        ),
                        correctOrderIds = listOf("w_tsu", "w_ki"),
                        solutionText = "つき (tsuki · moon)"
                    )
                )
            )
        )
    )

    private fun buildUnit5KatakanaLoanwords(): CurriculumUnit = CurriculumUnit(
        id = 5,
        unitLabel = "Unit 5",
        title = "Katakana & Café",
        jpSubtitle = "カタカナ・コーヒー・パン",
        bannerColor = PiplupCobalt,
        shadowColor = PiplupCobaltShadow,
        tips = listOf(
            GuidebookTip(
                title = "Katakana is used for foreign words",
                explanation = "Japanese menus and signs use Katakana for words borrowed from English and other languages.",
                exampleJp = "コーヒー と パン",
                exampleRomaji = "koohii to pan",
                exampleEn = "Coffee and bread"
            ),
            GuidebookTip(
                title = "Long vowels use a dash (ー)",
                explanation = "In Katakana, ー stretches the preceding vowel sound: コーヒー (ko-o-hi-i).",
                exampleJp = "コーヒー を ください。",
                exampleRomaji = "Koohii o kudasai.",
                exampleEn = "Coffee, please."
            )
        ),
        phrases = listOf(
            GuidebookPhrase("コーヒー", "koohii", "Coffee"),
            GuidebookPhrase("パン", "pan", "Bread"),
            GuidebookPhrase("テレビ", "terebi", "TV"),
            GuidebookPhrase("カメラ", "kamera", "Camera")
        ),
        lessons = listOf(
            Lesson(
                id = "u5_l1",
                unitId = 5,
                orderIndex = 12,
                title = "Katakana Vowels",
                jpSubtitle = "ア・イ・ウ・エ・オ",
                iconType = LessonIconType.STAR,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u5_l1_e1",
                        prompt = "Meet Katakana vowels",
                        japanese = "ア・イ・ウ",
                        reading = "ア (a) · イ (i) · ウ (u)",
                        romaji = "a · i · u",
                        meaning = "Sharp, angular counterparts of あ・い・う",
                        audioText = "あ、い、う",
                        emoji = "⚡"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u5_l1_e2",
                        prompt = "Finish Katakana vowels",
                        japanese = "エ・オ",
                        reading = "エ (e) · オ (o)",
                        romaji = "e · o",
                        meaning = "エ sounds like 'eh', オ sounds like 'oh'",
                        audioText = "え、お",
                        emoji = "✨"
                    ),
                    Exercise.MultipleChoice(
                        id = "u5_l1_e3",
                        prompt = "Which Katakana sounds like 'a'?",
                        targetDisplay = "a",
                        promptAudio = "あ",
                        options = listOf(
                            ChoiceCardOption("a", "ア", "あ", "a", "⚡"),
                            ChoiceCardOption("i", "イ", "い", "i", "🔹"),
                            ChoiceCardOption("u", "ウ", "う", "u", "🔹"),
                            ChoiceCardOption("e", "エ", "え", "e", "🔹")
                        ),
                        correctId = "a",
                        solutionText = "ア (a)",
                        hideOptionSubtext = true
                    ),
                    Exercise.CharacterTracing(
                        id = "u5_l1_e4",
                        prompt = "Trace Katakana 'ア'",
                        character = "ア",
                        romaji = "a",
                        strokes = 2,
                        strokeHint = "1. Top angle hook → 2. Sweeping downward leg"
                    ),
                    Exercise.PairMatching(
                        id = "u5_l1_e5",
                        prompt = "Match Katakana to romaji",
                        pairs = listOf(
                            MatchPair("p_ka", "ア", "a"),
                            MatchPair("p_ki", "イ", "i"),
                            MatchPair("p_ku", "ウ", "u"),
                            MatchPair("p_ke", "エ", "e"),
                            MatchPair("p_ko", "オ", "o")
                        ),
                        rightShuffledIds = listOf("p_ku", "p_ka", "p_ko", "p_ki", "p_ke")
                    )
                )
            ),
            Lesson(
                id = "u5_l2",
                unitId = 5,
                orderIndex = 13,
                title = "Café Loanwords",
                jpSubtitle = "コーヒー・パン・ケーキ",
                iconType = LessonIconType.RESTAURANT,
                xpReward = 25,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u5_l2_e1",
                        prompt = "New loanword",
                        japanese = "コーヒー",
                        reading = "こーひー",
                        romaji = "koohii",
                        meaning = "Coffee",
                        audioText = "コーヒー",
                        note = "Notice the long-vowel dash ー!",
                        emoji = "☕"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u5_l2_e2",
                        prompt = "New loanword",
                        japanese = "パン",
                        reading = "ぱん",
                        romaji = "pan",
                        meaning = "Bread",
                        audioText = "パン",
                        note = "Borrowed from Portuguese 'pão'.",
                        emoji = "🥐"
                    ),
                    Exercise.MultipleChoice(
                        id = "u5_l2_e3",
                        prompt = "Select the word for 'Coffee'",
                        targetDisplay = "Coffee",
                        promptAudio = "コーヒー",
                        options = listOf(
                            ChoiceCardOption("coffee", "コーヒー", "こーひー", "koohii", "☕"),
                            ChoiceCardOption("pan", "パン", "ぱん", "pan", "🥐"),
                            ChoiceCardOption("terebi", "テレビ", "てれび", "terebi", "📺"),
                            ChoiceCardOption("kamera", "カメラ", "かめら", "kamera", "📷")
                        ),
                        correctId = "coffee",
                        solutionText = "コーヒー (koohii)"
                    ),
                    Exercise.WordBank(
                        id = "u5_l2_e4",
                        prompt = "Translate to Japanese",
                        sourceText = "Coffee, please.",
                        audioText = "コーヒー を ください",
                        bankWords = listOf(
                            WordTile("w_kudasai", "ください", "kudasai", "ください"),
                            WordTile("w_coffee", "コーヒー", "koohii", "コーヒー"),
                            WordTile("w_o", "を", "o", "を"),
                            WordTile("w_pan", "パン", "pan", "パン")
                        ),
                        correctOrderIds = listOf("w_coffee", "w_o", "w_kudasai"),
                        solutionText = "コーヒー を ください"
                    ),
                    Exercise.WordBank(
                        id = "u5_l2_e5",
                        prompt = "Translate to English",
                        sourceText = "パン と コーヒー です。",
                        sourceSubtext = "pan to koohii desu.",
                        audioText = "パン と コーヒー です",
                        bankWords = listOf(
                            WordTile("en_coffee", "coffee"),
                            WordTile("en_and", "and"),
                            WordTile("en_bread", "Bread"),
                            WordTile("en_tea", "green tea")
                        ),
                        correctOrderIds = listOf("en_bread", "en_and", "en_coffee"),
                        solutionText = "Bread and coffee",
                        isReverseTranslation = true
                    )
                )
            )
        )
    )

    private fun buildUnit6NumbersAndNatureKanji(): CurriculumUnit = CurriculumUnit(
        id = 6,
        unitLabel = "Unit 6",
        title = "Numbers & Nature Kanji",
        jpSubtitle = "一・二・三・山・川",
        bannerColor = GlacierBlue,
        shadowColor = GlacierBlueShadow,
        tips = listOf(
            GuidebookTip(
                title = "Kanji began as pictures",
                explanation = "一 (one), 二 (two), 三 (three) count horizontal strokes, while 山 looks like three mountain peaks and 川 like a flowing river.",
                exampleJp = "山 と 川",
                exampleRomaji = "yama to kawa",
                exampleEn = "Mountain and river"
            )
        ),
        phrases = listOf(
            GuidebookPhrase("一・二・三", "ichi · ni · san", "One · Two · Three"),
            GuidebookPhrase("山", "yama", "Mountain"),
            GuidebookPhrase("川", "kawa", "River")
        ),
        lessons = listOf(
            Lesson(
                id = "u6_l1",
                unitId = 6,
                orderIndex = 14,
                title = "Kanji Numbers 1–3",
                jpSubtitle = "一・二・三",
                iconType = LessonIconType.BOOK,
                xpReward = 20,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u6_l1_e1",
                        prompt = "Kanji numbers",
                        japanese = "一・二・三",
                        reading = "いち · に · さん",
                        romaji = "ichi · ni · san",
                        meaning = "One · Two · Three",
                        audioText = "いち、に、さん",
                        note = "Each horizontal bar literally counts 1, 2, 3!",
                        emoji = "🔢"
                    ),
                    Exercise.CharacterTracing(
                        id = "u6_l1_e2",
                        prompt = "Trace '三' (Three)",
                        character = "三",
                        romaji = "san",
                        strokes = 3,
                        strokeHint = "1. Top → 2. Mid → 3. Longest bottom bar"
                    ),
                    Exercise.PairMatching(
                        id = "u6_l1_e3",
                        prompt = "Match the Kanji numbers",
                        pairs = listOf(
                            MatchPair("p_one", "一", "One (ichi)"),
                            MatchPair("p_two", "二", "Two (ni)"),
                            MatchPair("p_three", "三", "Three (san)"),
                            MatchPair("p_water", "水", "Water (mizu)")
                        ),
                        rightShuffledIds = listOf("p_three", "p_one", "p_water", "p_two")
                    )
                )
            ),
            Lesson(
                id = "u6_l2",
                unitId = 6,
                orderIndex = 15,
                title = "Nature Kanji",
                jpSubtitle = "山・川・木・火",
                iconType = LessonIconType.TROPHY,
                xpReward = 30,
                exercises = listOf(
                    Exercise.AudioFlashcard(
                        id = "u6_l2_e1",
                        prompt = "Nature Kanji",
                        japanese = "山・川",
                        reading = "やま · かわ",
                        romaji = "yama · kawa",
                        meaning = "Mountain · River",
                        audioText = "やま、かわ",
                        emoji = "⛰️"
                    ),
                    Exercise.AudioFlashcard(
                        id = "u6_l2_e2",
                        prompt = "Nature Kanji",
                        japanese = "木・火",
                        reading = "き · ひ",
                        romaji = "ki · hi",
                        meaning = "Tree · Fire",
                        audioText = "き、ひ",
                        emoji = "🌲"
                    ),
                    Exercise.CharacterTracing(
                        id = "u6_l2_e3",
                        prompt = "Trace '山' (Mountain)",
                        character = "山",
                        romaji = "yama",
                        strokes = 3,
                        strokeHint = "1. Center peak → 2. Left base → 3. Right peak"
                    ),
                    Exercise.PairMatching(
                        id = "u6_l2_e4",
                        prompt = "Match the Nature Kanji",
                        pairs = listOf(
                            MatchPair("p_yama", "山", "Mountain"),
                            MatchPair("p_kawa", "川", "River"),
                            MatchPair("p_ki", "木", "Tree"),
                            MatchPair("p_hi", "火", "Fire")
                        ),
                        rightShuffledIds = listOf("p_ki", "p_yama", "p_hi", "p_kawa")
                    )
                )
            )
        )
    )
}

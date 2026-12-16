package com.kanapath.app.data.curriculum

data class CharacterTileItem(
    val glyph: String,
    val romaji: String,
    val strokes: Int,
    val strokeHint: String,
    val meaning: String? = null,
    val speakText: String = glyph
)

/**
 * Canonical character grids for Hiragana, Katakana, and Starter Kanji.
 * Shared across the Characters tab and dynamic character drill generator.
 */
object CharacterCatalog {

    val hiraganaGrid: List<List<CharacterTileItem?>> = listOf(
        listOf(
            CharacterTileItem("あ", "a", 3, "1. Horizontal → 2. Curved spine → 3. Sweeping loop"),
            CharacterTileItem("い", "i", 2, "1. Left hook down → 2. Shorter right curve"),
            CharacterTileItem("う", "u", 2, "1. Top short dash → 2. Ear-shaped arc"),
            CharacterTileItem("え", "e", 2, "1. Top slant → 2. Z-curve with right tail"),
            CharacterTileItem("お", "o", 3, "1. Top bar → 2. Vertical loop → 3. Right dot")
        ),
        listOf(
            CharacterTileItem("か", "ka", 3, "1. Curve hook → 2. Diagonal → 3. Right tick"),
            CharacterTileItem("き", "ki", 4, "1–2. Two bars → 3. Spine → 4. Bottom curve"),
            CharacterTileItem("く", "ku", 1, "1. Crisp angle left then down-right"),
            CharacterTileItem("け", "ke", 3, "1. Left vertical → 2. Bar → 3. Right sweep"),
            CharacterTileItem("こ", "ko", 2, "1. Top short curve → 2. Bottom smile curve")
        ),
        listOf(
            CharacterTileItem("さ", "sa", 3, "1. Bar → 2. Diagonal → 3. Bottom arc"),
            CharacterTileItem("し", "shi", 1, "1. Straight down then curve up-right"),
            CharacterTileItem("す", "su", 2, "1. Bar → 2. Vertical down, loop, and tail"),
            CharacterTileItem("せ", "se", 3, "1. Bar → 2. Right hook → 3. Left L-curve"),
            CharacterTileItem("そ", "so", 1, "1. Continuous Z-stroke into C-curve")
        ),
        listOf(
            CharacterTileItem("た", "ta", 4, "1–2. Left cross → 3–4. Right small ko"),
            CharacterTileItem("ち", "chi", 2, "1. Bar → 2. Down and wide bottom loop"),
            CharacterTileItem("つ", "tsu", 1, "1. Sweep right then curl down-left"),
            CharacterTileItem("て", "te", 1, "1. Top bar then smooth C-curve"),
            CharacterTileItem("と", "to", 2, "1. Short slant → 2. Curved C-loop")
        ),
        listOf(
            CharacterTileItem("な", "na", 4, "1–2. Left cross → 3. Dot → 4. Lower loop"),
            CharacterTileItem("に", "ni", 3, "1. Left vertical → 2–3. Stacked curves"),
            CharacterTileItem("ぬ", "nu", 2, "1. Diagonal → 2. Large loop with knot"),
            CharacterTileItem("ね", "ne", 2, "1. Spine → 2. Zig-zag across + loop"),
            CharacterTileItem("の", "no", 1, "1. Single continuous spiral")
        ),
        listOf(
            CharacterTileItem("は", "ha", 3, "1. Left → 2. Bar → 3. Vertical + knot"),
            CharacterTileItem("ひ", "hi", 1, "1. Swoop down into U-shape and finish right"),
            CharacterTileItem("ふ", "fu", 4, "1. Top dot → 2. Center hook → 3–4. Side wings"),
            CharacterTileItem("へ", "he", 1, "1. Short climb then long slope down-right"),
            CharacterTileItem("ほ", "ho", 4, "1. Left → 2–3. Two bars → 4. Vertical knot")
        ),
        listOf(
            CharacterTileItem("ま", "ma", 3, "1–2. Two bars → 3. Center vertical + loop"),
            CharacterTileItem("み", "mi", 2, "1. Cursive 2 loop → 2. Right slash"),
            CharacterTileItem("む", "mu", 3, "1. Bar → 2. Loop sweep → 3. Right dot"),
            CharacterTileItem("め", "me", 2, "1. Diagonal → 2. Big open oval sweep"),
            CharacterTileItem("も", "mo", 3, "1. Curved J-hook → 2–3. Two crossbars")
        ),
        listOf(
            CharacterTileItem("や", "ya", 3, "1. Looping arch → 2. Top tick → 3. Leg"),
            null,
            CharacterTileItem("ゆ", "yu", 2, "1. Down + oval → 2. Vertical slash"),
            null,
            CharacterTileItem("よ", "yo", 2, "1. Short bar → 2. Vertical into loop")
        ),
        listOf(
            CharacterTileItem("ら", "ra", 2, "1. Top dash → 2. Vertical into round hook"),
            CharacterTileItem("り", "ri", 2, "1. Short left vertical → 2. Sweeping right"),
            CharacterTileItem("る", "ru", 1, "1. Number 3 shape with tight bottom loop"),
            CharacterTileItem("れ", "re", 2, "1. Spine → 2. Zig-zag and flick out"),
            CharacterTileItem("ろ", "ro", 1, "1. Open number 3 curve without loop")
        ),
        listOf(
            CharacterTileItem("わ", "wa", 2, "1. Spine → 2. Cross over into wide arc"),
            null, null, null,
            CharacterTileItem("を", "wo", 3, "1. Bar → 2. Bent spine → 3. Lower C-curve")
        ),
        listOf(
            CharacterTileItem("ん", "n", 1, "1. Diagonal down, bounce like 'h', sweep out"),
            null, null, null, null
        )
    )

    val katakanaGrid: List<List<CharacterTileItem?>> = listOf(
        listOf(
            CharacterTileItem("ア", "a", 2, "1. Top angle hook → 2. Sweeping downward leg", speakText = "あ"),
            CharacterTileItem("イ", "i", 2, "1. Left diagonal sweep → 2. Straight vertical", speakText = "い"),
            CharacterTileItem("ウ", "u", 3, "1. Top tick → 2. Left tick → 3. Roof angle", speakText = "う"),
            CharacterTileItem("エ", "e", 3, "1. Top bar → 2. Center vertical → 3. Bottom bar", speakText = "え"),
            CharacterTileItem("オ", "o", 3, "1. Bar → 2. Vertical hook → 3. Left diagonal", speakText = "お")
        ),
        listOf(
            CharacterTileItem("カ", "ka", 2, "1. Corner hook → 2. Diagonal sweep", speakText = "か"),
            CharacterTileItem("キ", "ki", 3, "1–2. Two slanted bars → 3. Diagonal spine", speakText = "き"),
            CharacterTileItem("ク", "ku", 2, "1. Short slant → 2. Top bar sweeping down-left", speakText = "く"),
            CharacterTileItem("ケ", "ke", 3, "1. Left slant → 2. Bar → 3. Curved leg", speakText = "け"),
            CharacterTileItem("コ", "ko", 2, "1. Top-right corner → 2. Bottom bar", speakText = "こ")
        ),
        listOf(
            CharacterTileItem("サ", "sa", 3, "1. Bar → 2. Left vertical → 3. Right curving leg", speakText = "さ"),
            CharacterTileItem("シ", "shi", 3, "1–2. Stacked dashes → 3. Sweep upward-right", speakText = "し"),
            CharacterTileItem("ス", "su", 2, "1. Top bar + sweep → 2. Right diagonal leg", speakText = "す"),
            CharacterTileItem("セ", "se", 2, "1. Slanted hook bar → 2. L-shaped frame", speakText = "せ"),
            CharacterTileItem("ソ", "so", 2, "1. Left tick → 2. Right sweep down-left", speakText = "そ")
        ),
        listOf(
            CharacterTileItem("タ", "ta", 3, "1. Left slant → 2. Top-right sweep → 3. Center dash", speakText = "た"),
            CharacterTileItem("チ", "chi", 3, "1. Top slant → 2. Bar → 3. Center curved leg", speakText = "ち"),
            CharacterTileItem("ツ", "tsu", 3, "1–2. Two vertical ticks → 3. Sweep down-left", speakText = "つ"),
            CharacterTileItem("テ", "te", 3, "1–2. Two bars → 3. Center curved drop", speakText = "て"),
            CharacterTileItem("ト", "to", 2, "1. Straight vertical → 2. Short right diagonal", speakText = "と")
        ),
        listOf(
            CharacterTileItem("ナ", "na", 2, "1. Bar → 2. Curved vertical sweep", speakText = "な"),
            CharacterTileItem("ニ", "ni", 2, "1. Short top bar → 2. Wider bottom bar", speakText = "に"),
            CharacterTileItem("ヌ", "nu", 2, "1. Top bar + left sweep → 2. Crossing slash", speakText = "ぬ"),
            CharacterTileItem("ネ", "ne", 4, "1. Tick → 2. Sweep → 3. Vertical → 4. Right tick", speakText = "ね"),
            CharacterTileItem("ノ", "no", 1, "1. Single clean diagonal sweep down-left", speakText = "の")
        ),
        listOf(
            CharacterTileItem("ハ", "ha", 2, "1. Left diagonal out → 2. Right diagonal out", speakText = "は"),
            CharacterTileItem("ヒ", "hi", 2, "1. Horizontal bar → 2. L-curve down & right", speakText = "ひ"),
            CharacterTileItem("フ", "fu", 1, "1. Horizontal right then crisp sweep down-left", speakText = "ふ"),
            CharacterTileItem("ヘ", "he", 1, "1. Short rise then long slope down-right", speakText = "へ"),
            CharacterTileItem("ホ", "ho", 4, "1. Bar → 2. Vertical → 3–4. Side ticks", speakText = "ほ")
        ),
        listOf(
            CharacterTileItem("マ", "ma", 2, "1. Bar + inward slash → 2. Lower tick", speakText = "ま"),
            CharacterTileItem("ミ", "mi", 3, "1–3. Three parallel slanted dashes", speakText = "み"),
            CharacterTileItem("ム", "mu", 2, "1. Slant down & across → 2. Closing tick", speakText = "む"),
            CharacterTileItem("メ", "me", 2, "1. Long diagonal left → 2. Crossing dash", speakText = "め"),
            CharacterTileItem("モ", "mo", 3, "1–2. Two bars → 3. Vertical L-bend across", speakText = "も")
        ),
        listOf(
            CharacterTileItem("ヤ", "ya", 2, "1. Slanted hook bar → 2. Straight spine", speakText = "や"),
            null,
            CharacterTileItem("ユ", "yu", 2, "1. Top-right corner → 2. Wide bottom bar", speakText = "ゆ"),
            null,
            CharacterTileItem("ヨ", "yo", 3, "1. Corner frame → 2. Mid bar → 3. Bottom bar", speakText = "よ")
        ),
        listOf(
            CharacterTileItem("ラ", "ra", 2, "1. Short top bar → 2. Bar + curved drop", speakText = "ら"),
            CharacterTileItem("リ", "ri", 2, "1. Short left vertical → 2. Long right sweep", speakText = "り"),
            CharacterTileItem("ル", "ru", 2, "1. Left leg out → 2. Right vertical with flick", speakText = "る"),
            CharacterTileItem("レ", "re", 1, "1. Straight down then crisp sweep up-right", speakText = "れ"),
            CharacterTileItem("ロ", "ro", 3, "1. Left side → 2. Top-right corner → 3. Bottom", speakText = "ろ")
        ),
        listOf(
            CharacterTileItem("ワ", "wa", 2, "1. Short left vertical → 2. Bar + sweeping leg", speakText = "わ"),
            null, null, null,
            CharacterTileItem("ヲ", "wo", 3, "1. Top bar → 2. Mid bar → 3. Sweeping curve", speakText = "を")
        ),
        listOf(
            CharacterTileItem("ン", "n", 2, "1. Top dash → 2. Sweeping stroke up-right", speakText = "ん"),
            null, null, null, null
        )
    )

    val starterKanjiGrid: List<List<CharacterTileItem?>> = listOf(
        listOf(
            CharacterTileItem("一", "ichi", 1, "1. Single firm horizontal stroke", "One", "いち"),
            CharacterTileItem("二", "ni", 2, "1. Short top bar → 2. Longer bottom bar", "Two", "に"),
            CharacterTileItem("三", "san", 3, "1. Top → 2. Mid → 3. Longest bottom bar", "Three", "さん"),
            CharacterTileItem("日", "hi / nichi", 4, "1. Left → 2. Top+right → 3. Mid → 4. Bottom", "Sun", "ひ"),
            CharacterTileItem("月", "tsuki", 4, "1. Curved left → 2. Hook → 3–4. Two bars", "Moon", "つき")
        ),
        listOf(
            CharacterTileItem("水", "mizu", 4, "1. Center spine → 2. Left wing → 3–4. Right", "Water", "みず"),
            CharacterTileItem("火", "hi", 4, "1–2. Side sparks → 3. Left → 4. Right flame", "Fire", "ひ"),
            CharacterTileItem("木", "ki", 4, "1. Bar → 2. Trunk → 3–4. Left & right roots", "Tree", "き"),
            CharacterTileItem("山", "yama", 3, "1. Center peak → 2. Left base → 3. Right peak", "Mountain", "やま"),
            CharacterTileItem("川", "kawa", 3, "1. Curved left → 2. Center → 3. Longest right", "River", "かわ")
        ),
        listOf(
            CharacterTileItem("人", "hito", 2, "1. Left sweeping leg → 2. Supporting right", "Person", "ひと"),
            CharacterTileItem("口", "kuchi", 3, "1. Left wall → 2. Top+right → 3. Base", "Mouth", "くち"),
            CharacterTileItem("目", "me", 5, "1–2. Frame → 3–4. Inner bars → 5. Bottom", "Eye", "め"),
            CharacterTileItem("手", "te", 4, "1. Top slant → 2–3. Two bars → 4. Hook", "Hand", "て"),
            CharacterTileItem("心", "kokoro", 4, "1. Left dot → 2. Bowl → 3–4. Top dots", "Heart", "こころ")
        )
    )

    val hiraganaItems: List<CharacterTileItem> by lazy { hiraganaGrid.flatten().filterNotNull() }
    val katakanaItems: List<CharacterTileItem> by lazy { katakanaGrid.flatten().filterNotNull() }
    val starterKanjiItems: List<CharacterTileItem> by lazy { starterKanjiGrid.flatten().filterNotNull() }
}

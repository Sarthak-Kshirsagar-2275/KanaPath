package com.kanapath.app.data.curriculum

import android.content.Context
import com.kanapath.app.data.model.ChoiceCardOption
import com.kanapath.app.data.model.CurriculumUnit
import com.kanapath.app.data.model.DialogueLine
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
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Loads scalable JSON-defined curriculum units from `assets/curriculum/units_n5.json`.
 * Supports Android AssetManager initialization as well as direct file loading in JVM tests.
 */
object CurriculumJsonLoader {

    @Volatile
    private var cachedUnits: List<CurriculumUnit>? = null

    fun initFromAssets(context: Context) {
        if (cachedUnits != null) return
        runCatching {
            context.assets.open("curriculum/units_n5.json").bufferedReader().use { reader ->
                cachedUnits = parseUnitsJson(reader.readText())
            }
        }
    }

    fun getExtendedUnits(): List<CurriculumUnit> {
        return cachedUnits ?: loadJvmFallback()?.also { cachedUnits = it } ?: emptyList()
    }

    private fun loadJvmFallback(): List<CurriculumUnit>? {
        val candidates = listOf(
            File("src/main/assets/curriculum/units_n5.json"),
            File("app/src/main/assets/curriculum/units_n5.json")
        )
        val file = candidates.firstOrNull { it.exists() } ?: return null
        return runCatching { parseUnitsJson(file.readText(Charsets.UTF_8)) }.getOrNull()
    }

    internal fun parseUnitsJson(raw: String): List<CurriculumUnit> {
        val root = JSONObject(raw)
        val unitsArr = root.optJSONArray("units") ?: return emptyList()
        val units = ArrayList<CurriculumUnit>(unitsArr.length())
        for (i in 0 until unitsArr.length()) {
            val u = unitsArr.getJSONObject(i)
            val (banner, shadow) = resolveUnitColors(u.optString("colorTheme", "blue"))
            units.add(
                CurriculumUnit(
                    id = u.getInt("id"),
                    unitLabel = u.getString("unitLabel"),
                    title = u.getString("title"),
                    jpSubtitle = u.getString("jpSubtitle"),
                    bannerColor = banner,
                    shadowColor = shadow,
                    tips = parseTips(u.optJSONArray("tips")),
                    phrases = parsePhrases(u.optJSONArray("phrases")),
                    lessons = parseLessons(u.getJSONArray("lessons"))
                )
            )
        }
        return units
    }

    private fun resolveUnitColors(theme: String) = when (theme.lowercase()) {
        "cobalt" -> PiplupCobalt to PiplupCobaltShadow
        "glacier" -> GlacierBlue to GlacierBlueShadow
        else -> PiplupBlue to PiplupBlueShadow
    }

    private fun parseTips(arr: JSONArray?): List<GuidebookTip> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            GuidebookTip(
                title = o.getString("title"),
                explanation = o.getString("explanation"),
                exampleJp = o.getString("exampleJp"),
                exampleRomaji = o.getString("exampleRomaji"),
                exampleEn = o.getString("exampleEn")
            )
        }
    }

    private fun parsePhrases(arr: JSONArray?): List<GuidebookPhrase> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            GuidebookPhrase(
                japanese = o.getString("japanese"),
                romaji = o.getString("romaji"),
                english = o.getString("english")
            )
        }
    }

    private fun parseLessons(arr: JSONArray): List<Lesson> {
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val iconType = runCatching {
                LessonIconType.valueOf(o.optString("iconType", "STAR").uppercase())
            }.getOrDefault(LessonIconType.STAR)

            Lesson(
                id = o.getString("id"),
                unitId = o.getInt("unitId"),
                orderIndex = o.getInt("orderIndex"),
                title = o.getString("title"),
                jpSubtitle = o.getString("jpSubtitle"),
                iconType = iconType,
                xpReward = o.optInt("xpReward", 20),
                exercises = parseExercises(o.getJSONArray("exercises"))
            )
        }
    }

    private fun parseExercises(arr: JSONArray): List<Exercise> {
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            when (val type = o.getString("type")) {
                "AudioFlashcard" -> Exercise.AudioFlashcard(
                    id = o.getString("id"),
                    prompt = o.optString("prompt", "New word"),
                    japanese = o.getString("japanese"),
                    reading = o.getString("reading"),
                    romaji = o.getString("romaji"),
                    meaning = o.getString("meaning"),
                    audioText = o.getString("audioText"),
                    note = o.optString("note", "").ifBlank { null },
                    emoji = o.optString("emoji", "✨")
                )

                "GrammarTip" -> Exercise.GrammarTip(
                    id = o.getString("id"),
                    prompt = o.optString("prompt", "Quick tip"),
                    headline = o.getString("headline"),
                    explanation = o.getString("explanation"),
                    highlightSymbol = o.getString("highlightSymbol"),
                    exampleJp = o.getString("exampleJp"),
                    exampleRomaji = o.getString("exampleRomaji"),
                    exampleEn = o.getString("exampleEn")
                )

                "MultipleChoice" -> {
                    val optsArr = o.getJSONArray("options")
                    val options = List(optsArr.length()) { idx ->
                        val opt = optsArr.getJSONObject(idx)
                        ChoiceCardOption(
                            id = opt.getString("id"),
                            japanese = opt.getString("japanese"),
                            furigana = opt.getString("furigana"),
                            romaji = opt.getString("romaji"),
                            emoji = opt.optString("emoji", "🔹")
                        )
                    }
                    Exercise.MultipleChoice(
                        id = o.getString("id"),
                        prompt = o.getString("prompt"),
                        targetDisplay = o.getString("targetDisplay"),
                        promptAudio = o.optString("promptAudio", "").ifBlank { null },
                        options = options,
                        correctId = o.getString("correctId"),
                        solutionText = o.getString("solutionText"),
                        hideOptionSubtext = o.optBoolean("hideOptionSubtext", false)
                    )
                }

                "WordBank" -> {
                    val tilesArr = o.getJSONArray("bankWords")
                    val tiles = List(tilesArr.length()) { idx ->
                        val t = tilesArr.getJSONObject(idx)
                        WordTile(
                            id = t.getString("id"),
                            text = t.getString("text"),
                            romaji = t.optString("romaji", "").ifBlank { null },
                            speakText = t.optString("speakText", "").ifBlank { null }
                        )
                    }
                    val correctArr = o.getJSONArray("correctOrderIds")
                    val correctIds = List(correctArr.length()) { idx -> correctArr.getString(idx) }
                    Exercise.WordBank(
                        id = o.getString("id"),
                        prompt = o.getString("prompt"),
                        sourceText = o.getString("sourceText"),
                        sourceSubtext = o.optString("sourceSubtext", "").ifBlank { null },
                        audioText = o.optString("audioText", "").ifBlank { null },
                        bankWords = tiles,
                        correctOrderIds = correctIds,
                        solutionText = o.getString("solutionText"),
                        isReverseTranslation = o.optBoolean("isReverseTranslation", false)
                    )
                }

                "PairMatching" -> {
                    val pairsArr = o.getJSONArray("pairs")
                    val pairs = List(pairsArr.length()) { idx ->
                        val p = pairsArr.getJSONObject(idx)
                        MatchPair(
                            id = p.getString("id"),
                            japanese = p.getString("japanese"),
                            meaning = p.getString("meaning")
                        )
                    }
                    val rightArr = o.getJSONArray("rightShuffledIds")
                    val rightIds = List(rightArr.length()) { idx -> rightArr.getString(idx) }
                    Exercise.PairMatching(
                        id = o.getString("id"),
                        prompt = o.optString("prompt", "Tap the matching pairs"),
                        pairs = pairs,
                        rightShuffledIds = rightIds
                    )
                }

                "CharacterTracing" -> Exercise.CharacterTracing(
                    id = o.getString("id"),
                    prompt = o.optString("prompt", "Trace this character"),
                    character = o.getString("character"),
                    romaji = o.getString("romaji"),
                    strokes = o.getInt("strokes"),
                    strokeHint = o.getString("strokeHint")
                )

                "DialogueReading" -> {
                    val linesArr = o.getJSONArray("lines")
                    val lines = List(linesArr.length()) { idx ->
                        val l = linesArr.getJSONObject(idx)
                        DialogueLine(
                            speaker = l.getString("speaker"),
                            japanese = l.getString("japanese"),
                            reading = l.getString("reading"),
                            romaji = l.getString("romaji"),
                            english = l.getString("english")
                        )
                    }
                    val optsArr = o.getJSONArray("options")
                    val options = List(optsArr.length()) { idx ->
                        val opt = optsArr.getJSONObject(idx)
                        ChoiceCardOption(
                            id = opt.getString("id"),
                            japanese = opt.getString("japanese"),
                            furigana = opt.getString("furigana"),
                            romaji = opt.getString("romaji"),
                            emoji = opt.optString("emoji", "chat")
                        )
                    }
                    Exercise.DialogueReading(
                        id = o.getString("id"),
                        prompt = o.optString("prompt", "Read the dialogue"),
                        title = o.getString("title"),
                        lines = lines,
                        question = o.getString("question"),
                        options = options,
                        correctId = o.getString("correctId"),
                        solutionText = o.getString("solutionText")
                    )
                }

                else -> error("Unknown exercise type: $type")
            }
        }
    }
}

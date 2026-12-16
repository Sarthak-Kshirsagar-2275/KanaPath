package com.kanapath.app.domain.tracing

import android.content.Context
import org.json.JSONObject
import java.io.File

/**
 * Loads normalized [0..1] stroke-order polyline templates generated from KanjiVG (CC-BY-SA 3.0).
 * On Android, initialized via [initFromAssets]; on local JVM unit tests, auto-loads from assets path.
 */
object CharacterTemplates {

    @Volatile
    private var loadedTemplates: Map<String, List<List<NormalizedPoint>>>? = null

    fun initFromAssets(context: Context) {
        if (loadedTemplates != null) return
        runCatching {
            context.assets.open("tracing/kanjivg_templates.json").bufferedReader().use { reader ->
                loadedTemplates = parseJson(reader.readText())
            }
        }
    }

    fun loadFromJsonString(rawJson: String) {
        loadedTemplates = parseJson(rawJson)
    }

    fun getTemplate(character: String): List<List<NormalizedPoint>>? {
        val current = loadedTemplates ?: loadJvmFallback()?.also { loadedTemplates = it }
        return current?.get(character)
    }

    private fun loadJvmFallback(): Map<String, List<List<NormalizedPoint>>>? {
        val candidates = listOf(
            File("src/main/assets/tracing/kanjivg_templates.json"),
            File("app/src/main/assets/tracing/kanjivg_templates.json")
        )
        val file = candidates.firstOrNull { it.exists() } ?: return null
        return runCatching { parseJson(file.readText(Charsets.UTF_8)) }.getOrNull()
    }

    private fun parseJson(raw: String): Map<String, List<List<NormalizedPoint>>> {
        val root = JSONObject(raw)
        val charsObj = root.optJSONObject("characters") ?: return emptyMap()
        val result = HashMap<String, List<List<NormalizedPoint>>>(charsObj.length())
        val keys = charsObj.keys()
        while (keys.hasNext()) {
            val glyph = keys.next()
            val strokesArr = charsObj.optJSONArray(glyph) ?: continue
            val strokes = ArrayList<List<NormalizedPoint>>(strokesArr.length())
            for (s in 0 until strokesArr.length()) {
                val ptsArr = strokesArr.optJSONArray(s) ?: continue
                val pts = ArrayList<NormalizedPoint>(ptsArr.length())
                for (p in 0 until ptsArr.length()) {
                    val pair = ptsArr.optJSONArray(p) ?: continue
                    if (pair.length() >= 2) {
                        pts.add(NormalizedPoint(pair.getDouble(0).toFloat(), pair.getDouble(1).toFloat()))
                    }
                }
                if (pts.isNotEmpty()) strokes.add(pts)
            }
            if (strokes.isNotEmpty()) result[glyph] = strokes
        }
        return result
    }
}

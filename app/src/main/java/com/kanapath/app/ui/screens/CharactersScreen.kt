package com.kanapath.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.data.curriculum.CharacterTileItem
import com.kanapath.app.data.repository.JapaneseCurriculumRepository
import com.kanapath.app.ui.components.DuoButton
import com.kanapath.app.ui.components.DuoCard3D
import com.kanapath.app.ui.components.TracingCanvasPad
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupBlueShadow

@Composable
fun CharactersScreen(
    charMastery: Map<String, Int>,
    audioManager: JapaneseAudioManager,
    onBoostMastery: (String) -> Unit,
    onStartCharacterDrill: (scriptTab: Int) -> Unit
) {
    val colors = LocalPenguinColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var kanaSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Basic, 1 = Dakuten, 2 = Combo
    var tracingItem by remember { mutableStateOf<CharacterTileItem?>(null) }

    val gridRows = when (selectedTab) {
        0 -> when (kanaSubTab) {
            1 -> com.kanapath.app.data.curriculum.CharacterCatalog.hiraganaDakutenGrid
            2 -> com.kanapath.app.data.curriculum.CharacterCatalog.hiraganaComboGrid
            else -> JapaneseCurriculumRepository.hiraganaGrid
        }
        1 -> when (kanaSubTab) {
            1 -> com.kanapath.app.data.curriculum.CharacterCatalog.katakanaDakutenGrid
            2 -> com.kanapath.app.data.curriculum.CharacterCatalog.katakanaComboGrid
            else -> JapaneseCurriculumRepository.katakanaGrid
        }
        else -> JapaneseCurriculumRepository.starterKanjiGrid
    }

    val allItemsInTab = remember(gridRows) { gridRows.flatten().filterNotNull() }
    val masteredCount = allItemsInTab.count { (charMastery[it.glyph] ?: 0) >= 100 }
    val scriptName = when (selectedTab) {
        0 -> "Hiragana"
        1 -> "Katakana"
        else -> "Kanji"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Characters", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "$masteredCount / ${allItemsInTab.size} mastered",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (masteredCount == allItemsInTab.size) colors.accessibleGoldText else colors.subtleText
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.recessedBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Hiragana", "Katakana", "Kanji").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) PiplupBlue else Color.Transparent)
                            .semantics { role = Role.Tab }
                            .clickable {
                                audioManager.playTap()
                                selectedTab = idx
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Color.White else colors.subtleText
                        )
                    }
                }
            }

            if (selectedTab != 2) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Basic", "Dakuten (゛/゜)", "Combo (ゃ/ゅ/ょ)").forEachIndexed { idx, label ->
                        val active = kanaSubTab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) colors.selectedBackground else colors.recessedBackground)
                                .border(
                                    1.dp,
                                    if (active) PiplupBlue else colors.cardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    audioManager.playTap()
                                    kanaSubTab = idx
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) colors.accessibleBlueText else colors.subtleText
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = colors.cardBorder, thickness = 1.5.dp)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            item(key = "learn_characters_cta") {
                DuoButton(
                    text = "Practice $scriptName",
                    containerColor = PiplupBlue,
                    shadowColor = PiplupBlueShadow,
                    onClick = {
                        audioManager.playTap()
                        onStartCharacterDrill(selectedTab)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tap any character to hear it and practice stroke order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.subtleText
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (selectedTab != 2 && kanaSubTab != 2) {
                item(key = "vowel_headers_${selectedTab}_$kanaSubTab") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("A", "I", "U", "E", "O").forEach { vowel ->
                            Text(
                                text = vowel,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.subtleText
                            )
                        }
                    }
                }
            }

            itemsIndexed(gridRows, key = { idx, _ -> "${selectedTab}_${kanaSubTab}_row_$idx" }) { _, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { cell ->
                        if (cell == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val mastery = (charMastery[cell.glyph] ?: 0).coerceIn(0, 100)
                            DuoCard3D(
                                onClick = {
                                    audioManager.speakJapanese(cell.speakText)
                                    tracingItem = cell
                                },
                                modifier = Modifier.weight(1f),
                                lipHeight = 3.dp,
                                shape = RoundedCornerShape(12.dp),
                                borderColor = if (mastery >= 100) BeakGold else colors.cardBorder,
                                shadowColor = if (mastery >= 100) BeakGold else colors.cardShadow,
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = cell.glyph,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = cell.meaning ?: cell.romaji,
                                        fontSize = 10.sp,
                                        letterSpacing = (-0.2).sp,
                                        color = colors.subtleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { mastery / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = if (mastery >= 100) BeakGold else PiplupBlue,
                                        trackColor = colors.cardBorder,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    tracingItem?.let { item ->
        var drawnCount by remember(item.glyph) { mutableIntStateOf(0) }
        var isTracingValid by remember(item.glyph) { mutableStateOf(false) }
        val remaining = (item.strokes - drawnCount).coerceAtLeast(0)

        Dialog(
            onDismissRequest = { tracingItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(2.dp, colors.cardBorder, RoundedCornerShape(24.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PiplupBlue)
                                .clickable { audioManager.speakJapanese(item.speakText) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${item.glyph}  ·  ${item.romaji}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = (item.meaning?.let { "$it · " } ?: "") + "${charMastery[item.glyph] ?: 0}% mastered",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.subtleText
                            )
                        }
                    }
                    IconButton(onClick = { tracingItem = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.subtleText)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (item.isTraceable) {
                    TracingCanvasPad(
                        character = item.glyph,
                        targetStrokes = item.strokes,
                        strokeHint = item.strokeHint,
                        onStrokesChanged = { drawnCount = it },
                        onValidationChanged = { isTracingValid = it.isValid }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    val buttonLabel = when {
                        remaining == 0 && isTracingValid -> "Done (+25% Mastery)"
                        remaining == 0 -> "Trace Inside Guide"
                        remaining == 1 -> "Draw 1 More Stroke"
                        else -> "Draw $remaining More Strokes"
                    }
                    DuoButton(
                        text = buttonLabel,
                        enabled = remaining == 0 && isTracingValid,
                        onClick = {
                            audioManager.playCorrect()
                            onBoostMastery(item.glyph)
                            tracingItem = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.recessedBackground)
                            .border(1.5.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.glyph,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.strokeHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.subtleText,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    DuoButton(
                        text = "Listen & Mark Practiced (+25%)",
                        onClick = {
                            audioManager.speakJapanese(item.speakText)
                            onBoostMastery(item.glyph)
                            tracingItem = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

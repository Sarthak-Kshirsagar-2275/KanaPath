package com.kanapath.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CurrencyYen
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Filter1
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.Filter3
import androidx.compose.material.icons.rounded.Filter4
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.CardinalRed
import com.kanapath.app.ui.theme.FlameOrange
import com.kanapath.app.ui.theme.GlacierBlue
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupCobalt

private data class VectorBadgeSpec(
    val icon: ImageVector,
    val tint: Color,
    val bgAlpha: Float = 0.14f
)

/**
 * Renders a crisp scalable Vector SVG badge in place of small system emojis.
 */
@Composable
fun KanaVisualBadge(
    key: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val colors = LocalPenguinColors.current
    val spec = resolveSpec(key, colors.accessibleBlueText, colors.accessibleGoldText, colors.accessibleRedText)
    val corner = (size.value * 0.28f).dp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(spec?.tint?.copy(alpha = spec.bgAlpha) ?: colors.selectedBackground)
            .border(
                width = 1.5.dp,
                color = (spec?.tint ?: PiplupBlue).copy(alpha = 0.28f),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (spec != null) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.tint,
                modifier = Modifier.size(size * 0.56f)
            )
        } else {
            Text(
                text = key.take(2),
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.accessibleBlueText
            )
        }
    }
}

private fun resolveSpec(
    key: String,
    blue: Color,
    gold: Color,
    red: Color
): VectorBadgeSpec? = when (key) {
    "💧" -> VectorBadgeSpec(Icons.Rounded.WaterDrop, PiplupBlue)
    "🍵" -> VectorBadgeSpec(Icons.Rounded.LocalCafe, GlacierBlue)
    "☕" -> VectorBadgeSpec(Icons.Rounded.LocalCafe, FlameOrange)
    "🍚" -> VectorBadgeSpec(Icons.Rounded.RiceBowl, blue)
    "🍣", "🍱" -> VectorBadgeSpec(Icons.Rounded.SetMeal, CardinalRed)
    "🥐" -> VectorBadgeSpec(Icons.Rounded.BakeryDining, FlameOrange)
    "🍽️", "😋" -> VectorBadgeSpec(Icons.Rounded.Restaurant, PiplupCobalt)
    "👋" -> VectorBadgeSpec(Icons.Rounded.WavingHand, blue)
    "☀️" -> VectorBadgeSpec(Icons.Rounded.WbSunny, gold)
    "🙏", "🙇" -> VectorBadgeSpec(Icons.Rounded.Favorite, red)
    "🎵" -> VectorBadgeSpec(Icons.Rounded.MusicNote, PiplupCobalt)
    "✨", "🎉", "🌀" -> VectorBadgeSpec(Icons.Rounded.AutoAwesome, blue)
    "🔤", "あ", "漢" -> VectorBadgeSpec(Icons.Rounded.Translate, blue)
    "🔹" -> VectorBadgeSpec(Icons.Rounded.Pin, blue)
    "❓" -> VectorBadgeSpec(Icons.AutoMirrored.Rounded.HelpOutline, PiplupCobalt)
    "🔑" -> VectorBadgeSpec(Icons.Rounded.Key, gold)
    "🪁", "⚡" -> VectorBadgeSpec(Icons.Rounded.Bolt, gold)
    "❄️" -> VectorBadgeSpec(Icons.Rounded.AcUnit, GlacierBlue)
    "🌊", "🎣" -> VectorBadgeSpec(Icons.Rounded.Waves, PiplupBlue)
    "⛰️" -> VectorBadgeSpec(Icons.Rounded.Landscape, GlacierBlue)
    "🌲" -> VectorBadgeSpec(Icons.Rounded.Park, GlacierBlue)
    "🔢", "🔟" -> VectorBadgeSpec(Icons.Rounded.Pin, PiplupCobalt)
    "🎒" -> VectorBadgeSpec(Icons.Rounded.School, blue)
    "👩‍🏫" -> VectorBadgeSpec(Icons.AutoMirrored.Rounded.MenuBook, PiplupCobalt)
    "🙋" -> VectorBadgeSpec(Icons.Rounded.Face, blue)
    "🇯🇵" -> VectorBadgeSpec(Icons.Rounded.Flag, red)
    "📏" -> VectorBadgeSpec(Icons.Rounded.Straighten, blue)
    "💴" -> VectorBadgeSpec(Icons.Rounded.CurrencyYen, gold)
    "🗺️" -> VectorBadgeSpec(Icons.Rounded.Map, PiplupCobalt)
    "🧭" -> VectorBadgeSpec(Icons.Rounded.Explore, GlacierBlue)
    "📍" -> VectorBadgeSpec(Icons.Rounded.LocationOn, red)
    "🚶" -> VectorBadgeSpec(Icons.AutoMirrored.Rounded.DirectionsWalk, blue)
    "🏆" -> VectorBadgeSpec(Icons.Rounded.EmojiEvents, BeakGold)
    "1️⃣" -> VectorBadgeSpec(Icons.Rounded.Filter1, blue)
    "2️⃣" -> VectorBadgeSpec(Icons.Rounded.Filter2, blue)
    "3️⃣" -> VectorBadgeSpec(Icons.Rounded.Filter3, blue)
    "4️⃣" -> VectorBadgeSpec(Icons.Rounded.Filter4, blue)
    "chat" -> VectorBadgeSpec(Icons.Rounded.ChatBubbleOutline, blue)
    "celebrate" -> VectorBadgeSpec(Icons.Rounded.Celebration, gold)
    else -> null
}

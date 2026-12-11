package com.tensei.ytxtube

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * "Frosted glass" look for DyllMusic, in the style of Apple's translucent panels.
 *
 * It is deliberately cheap: a static aurora of soft colour blobs sits behind the content and the
 * cards are translucent white gradients with a thin light edge. Nothing is sampled or blurred per
 * frame, so it stays smooth on low and mid range phones. Colours follow the selected palette.
 */
private val GlassCardShape = RoundedCornerShape(22.dp)

/** Soft multi-colour background (aurora) built from the current palette. */
fun Modifier.auroraBackground(): Modifier = composed {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val amoled = ThemeSettings.mode == "amoled"
    val base = if (amoled) Color.Black else c.background
    val a = if (dark) (if (amoled) 0.30f else 0.42f) else 0.34f
    val p = if (dark) c.primary else c.primaryContainer
    val t = if (dark) c.tertiary else c.tertiaryContainer
    val s = if (dark) c.secondary else c.secondaryContainer
    drawBehind {
        drawRect(base)
        val w = size.width
        val h = size.height
        drawRect(
            Brush.radialGradient(listOf(p.copy(alpha = a), Color.Transparent), center = Offset(w * 0.10f, h * 0.06f), radius = w * 1.0f),
        )
        drawRect(
            Brush.radialGradient(listOf(t.copy(alpha = a * 0.9f), Color.Transparent), center = Offset(w * 1.0f, h * 0.38f), radius = w * 0.95f),
        )
        drawRect(
            Brush.radialGradient(listOf(s.copy(alpha = a), Color.Transparent), center = Offset(w * 0.15f, h * 0.88f), radius = w * 1.0f),
        )
    }
}

/** A translucent frosted panel: light gradient fill plus a thin highlight edge. */
fun Modifier.glassCard(shape: Shape = GlassCardShape): Modifier = composed {
    val dark = isDarkTheme()
    val fill = remember(dark) {
        Brush.verticalGradient(
            if (dark) listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
            else listOf(Color.White.copy(alpha = 0.70f), Color.White.copy(alpha = 0.40f)),
        )
    }
    val edge = remember(dark) {
        Brush.linearGradient(
            if (dark) listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.18f))
            else listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.65f)),
        )
    }
    this
        .clip(shape)
        .background(fill)
        .border(1.dp, edge, shape)
}

/** Small frosted pill with an icon and a label (used under the music player). */
@Composable
fun GlassPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val tint = if (active) c.primary else c.onSurfaceVariant
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .glassCard(RoundedCornerShape(20.dp))
            .androidx_clickable(onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
        androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
        androidx.compose.material3.Text(
            label,
            color = tint,
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            maxLines = 1,
        )
    }
}

private fun Modifier.androidx_clickable(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))

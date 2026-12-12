package com.tensei.ytxtube

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfo

/**
 * Audio quality choice. YouTube only serves lossy audio (Opus about 50-160 kbps, AAC 128 kbps);
 * there is no FLAC or hi-res. This picks which of those encodings is played.
 */
enum class AudioQualityMode(val label: String, val subtitle: String) {
    AUTO("Otomatis", "Tertinggi, turun ke sedang kalau jaringan lambat"),
    HIGH("Tertinggi", "Bitrate terbesar yang tersedia (biasanya Opus ±130–160 kbps)"),
    MEDIUM("Sedang", "Sekitar 128 kbps, lebih hemat data"),
    LOW("Hemat data", "Bitrate terendah yang tersedia"),
}

object AudioQualityPreference {
    private const val KEY = "audio_quality_mode"
    private var prefs: SharedPreferences? = null

    var mode by mutableStateOf(AudioQualityMode.AUTO)
        private set

    fun init(context: Context) {
        prefs = context.getSharedPreferences("playback", Context.MODE_PRIVATE)
        mode = runCatching { AudioQualityMode.valueOf(prefs?.getString(KEY, "AUTO") ?: "AUTO") }
            .getOrDefault(AudioQualityMode.AUTO)
    }

    fun set(value: AudioQualityMode) {
        mode = value
        prefs?.edit()?.putString(KEY, value.name)?.apply()
    }

    /** Re-chooses the encoding inside the same language track as [base] according to the mode. */
    fun pickEncoding(info: StreamInfo, base: AudioStream): AudioStream {
        val key = audioTrackKey(base)
        val same = info.audioStreams
            .filter { it.isUrl && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP && audioTrackKey(it) == key }
            .ifEmpty { return base }
        val ranked = same.filter { it.averageBitrate > 0 }.sortedBy { it.averageBitrate }
        if (ranked.isEmpty()) return base
        val effective = when (mode) {
            AudioQualityMode.AUTO -> if (NetworkSpeed.sustainableKbps() < 1200) AudioQualityMode.MEDIUM else AudioQualityMode.HIGH
            else -> mode
        }
        return when (effective) {
            AudioQualityMode.HIGH, AudioQualityMode.AUTO -> ranked.last()
            AudioQualityMode.MEDIUM -> ranked.lastOrNull { it.averageBitrate <= 135 } ?: ranked.first()
            AudioQualityMode.LOW -> ranked.first()
        }
    }

    /** Honest label for the stream that is really playing, e.g. "OPUS · 131 KBPS". */
    fun describe(stream: AudioStream?): String {
        if (stream == null) return "AUDIO"
        val codec = stream.codec?.lowercase().orEmpty()
        val name = when {
            "opus" in codec -> "OPUS"
            "mp4a" in codec -> "AAC"
            stream.format == MediaFormat.WEBM -> "OPUS"
            stream.format == MediaFormat.M4A -> "AAC"
            else -> "AUDIO"
        }
        val kbps = stream.averageBitrate
        return if (kbps > 0) "$name · $kbps KBPS" else name
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioQualitySheet(playingLabel: String, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 4.dp)) {
            Text("Kualitas audio", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.onSurface)
            Text(
                "Sedang diputar: $playingLabel. Berlaku mulai lagu berikutnya. YouTube hanya menyediakan audio terkompresi (tanpa FLAC/hi-res).",
                fontSize = 12.5.sp,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AudioQualityMode.values().forEach { m ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .glassCard(RoundedCornerShape(16.dp))
                            .clickable { AudioQualityPreference.set(m); onDismiss() }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(m.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                            Text(m.subtitle, fontSize = 12.sp, color = c.onSurfaceVariant)
                        }
                        if (AudioQualityPreference.mode == m) {
                            Icon(Icons.Rounded.Check, null, tint = c.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

package com.tensei.ytxtube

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Sleep timer for DyllMusic. It lives at app level (not in the player screen) so it keeps counting
 * when the player is collapsed or the screen is off. The volume fades out over the last 15 seconds.
 */
object SleepTimer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    /** Wall-clock time the timer fires; 0 when not counting down by time. */
    private var endAtMs = 0L
    var remainingMs by mutableLongStateOf(0L)
        private set
    var endOfTrack by mutableStateOf(false)
        private set

    val active: Boolean get() = endAtMs > 0L || endOfTrack

    fun startMinutes(state: PlayerState, minutes: Int) {
        cancel(state)
        endAtMs = System.currentTimeMillis() + minutes * 60_000L
        remainingMs = minutes * 60_000L
        run(state, null)
    }

    fun startEndOfTrack(state: PlayerState) {
        cancel(state)
        endOfTrack = true
        run(state, state.current?.id)
    }

    fun cancel(state: PlayerState?) {
        job?.cancel()
        job = null
        endAtMs = 0L
        remainingMs = 0L
        endOfTrack = false
        runCatching { state?.controller?.volume = 1f }
    }

    private fun run(state: PlayerState, trackId: String?) {
        job = scope.launch {
            while (true) {
                delay(500)
                val player = state.controller
                if (endOfTrack) {
                    val now = state.current?.id
                    if (now != trackId) {
                        player?.pause()
                        cancel(state)
                        return@launch
                    }
                    continue
                }
                val left = endAtMs - System.currentTimeMillis()
                remainingMs = left.coerceAtLeast(0L)
                if (left <= 0L) {
                    player?.pause()
                    cancel(state)
                    return@launch
                }
                if (left < 15_000L) runCatching { player?.volume = (left / 15_000f).coerceIn(0.05f, 1f) }
            }
        }
    }

    fun label(): String {
        if (endOfTrack) return "Akhir lagu"
        val total = (remainingMs / 1000).toInt()
        return "%d:%02d".format(total / 60, total % 60)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(state: PlayerState, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bedtime, null, tint = c.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(10.dp))
                Text("Timer tidur", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.onSurface)
            }
            Text(
                if (SleepTimer.active) "Berhenti otomatis: ${SleepTimer.label()}" else "Musik berhenti sendiri setelah waktu yang dipilih.",
                fontSize = 13.sp,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 15, 30, 45, 60, 90).forEach { m ->
                    TimerRow("$m menit", false) { SleepTimer.startMinutes(state, m); onDismiss() }
                }
                TimerRow("Akhir lagu ini", SleepTimer.endOfTrack) { SleepTimer.startEndOfTrack(state); onDismiss() }
                if (SleepTimer.active) TimerRow("Matikan timer", false) { SleepTimer.cancel(state); onDismiss() }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TimerRow(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, modifier = Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.onSurface)
        if (selected) Icon(Icons.Rounded.Check, null, tint = c.primary, modifier = Modifier.size(20.dp))
    }
}

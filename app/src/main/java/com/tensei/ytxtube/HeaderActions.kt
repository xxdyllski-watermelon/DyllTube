package com.tensei.ytxtube

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/** Search + Settings buttons shown at the top right of every main screen. */
@Composable
fun HeaderActions(onSearch: () -> Unit, onSettings: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        CircleAction(Icons.Rounded.Search, "Search", onSearch)
        SettingsAction(onSettings)
    }
}

@Composable
fun SettingsAction(onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val backdrop = LocalGlassBackdrop.current
    val glass = if (backdrop != null) {
        Modifier.liquidGlass(
            backdrop,
            glassSpec(
                shape = CircleShape,
                tint = c.surfaceContainerHighest.copy(alpha = 0.46f),
                blur = 20.dp,
                refractionHeight = 12.dp,
                refractionAmount = 18.dp,
            ),
        )
    } else {
        Modifier.background(c.surfaceContainerHigh)
    }
    Box(
        Modifier.size(42.dp).pressable(onClick = onClick).clip(CircleShape).then(glass),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Settings, "Settings", tint = c.onSurface, modifier = Modifier.size(23.dp))
    }
}

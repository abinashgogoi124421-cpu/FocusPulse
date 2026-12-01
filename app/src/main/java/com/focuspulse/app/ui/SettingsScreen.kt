package com.focuspulse.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focuspulse.app.FocusApp

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    var limit by remember { mutableIntStateOf(app.prefs.dailyLimitMinutes) }
    var warn by remember { mutableIntStateOf(app.prefs.warnThresholdPercent) }
    var notif by remember { mutableStateOf(app.prefs.notificationsEnabled) }
    var reels by remember { mutableStateOf(app.prefs.reelsBlockEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        Text("Daily limit: $limit min", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = limit.toFloat(),
            onValueChange = { limit = it.toInt() },
            valueRange = 30f..600f,
            onValueChangeFinished = { app.prefs.dailyLimitMinutes = limit }
        )

        Text("Warn at $warn% of limit", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = warn.toFloat(),
            onValueChange = { warn = it.toInt() },
            valueRange = 50f..100f,
            onValueChangeFinished = { app.prefs.warnThresholdPercent = warn }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Notifications", style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = notif,
                onCheckedChange = {
                    notif = it
                    app.prefs.notificationsEnabled = it
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Warn on reels", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Extra warnings for short-form apps",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = reels,
                onCheckedChange = {
                    reels = it
                    app.prefs.reelsBlockEnabled = it
                }
            )
        }

        Button(onClick = {
            limit = 180
            warn = 80
            notif = true
            reels = false
            app.prefs.dailyLimitMinutes = 180
            app.prefs.warnThresholdPercent = 80
            app.prefs.notificationsEnabled = true
            app.prefs.reelsBlockEnabled = false
        }) {
            Text("Reset to defaults")
        }

        Text(
            "FocusPulse v1.0 — your data stays on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

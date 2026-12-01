package com.focuspulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focuspulse.app.FocusApp
import com.focuspulse.app.analysis.Analyzer
import com.focuspulse.app.analysis.InsightTone
import com.focuspulse.app.usage.UsageCollector

@Composable
fun InsightsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    val day = remember { UsageCollector.todayStart() }
    val usage by app.repository.observeDay(day).collectAsState(initial = emptyList())
    val insights = Analyzer.insights(
        usage,
        app.prefs.dailyLimitMinutes,
        app.prefs.warnThresholdPercent
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Smart insights", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Your behaviour analysis for today",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        insights.forEach { ins ->
            val accent = when (ins.tone) {
                InsightTone.GOOD -> Color(0xFF4ADE80)
                InsightTone.WARN -> Color(0xFFFF6B6B)
                InsightTone.NEUTRAL -> Color(0xFFB388FF)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = ins.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = accent
                    )
                    Text(
                        text = ins.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

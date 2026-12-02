package com.focuspulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focuspulse.app.FocusApp
import com.focuspulse.app.analysis.Analyzer
import com.focuspulse.app.ui.components.BarChart
import com.focuspulse.app.ui.components.PolygonChart
import com.focuspulse.app.ui.components.RingChart
import com.focuspulse.app.usage.Category
import com.focuspulse.app.usage.UsageCollector

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    val day = UsageCollector.todayStart()
    val flow = remember(day) { app.repository.observeDay(day) }
    val usage by flow.collectAsState(initial = emptyList())
    val totalMs = usage.sumOf { it.totalForegroundMs }
    val limitMs = app.prefs.dailyLimitMinutes * 60_000L
    val progress = if (limitMs <= 0) {
        0f
    } else {
        totalMs.toFloat() / limitMs.toFloat()
    }
    val categories = listOf(
        Category.STUDY,
        Category.WORK,
        Category.SOCIAL,
        Category.REELS,
        Category.GAME,
        Category.OTHER
    )
    val totals = Analyzer.categoryTotals(usage)
    val maxCat = totals.values.maxOrNull()?.coerceAtLeast(1L) ?: 1L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Today",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Screen time overview",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RingChart(
                    progress = progress,
                    centerText = Analyzer.fmt(totalMs),
                    centerSub = "of ${app.prefs.dailyLimitMinutes}m goal"
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = when {
                        progress >= 1f -> "You hit your limit. Take a break."
                        progress >= 0.7f -> "Approaching your goal limit."
                        else -> "You are doing fine today."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Category shape",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                val values = categories.map { category ->
                    val categoryTotal = totals[category.name] ?: 0L
                    categoryTotal.toFloat() / maxCat.toFloat()
                }

                PolygonChart(values = values)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    categories.forEach { category ->
                        Text(
                            text = category.label.take(4),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "By category",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                BarChart(
                    entries = categories.map { category ->
                        category.label to (totals[category.name] ?: 0L)
                    }
                )
            }
        }
    }
}

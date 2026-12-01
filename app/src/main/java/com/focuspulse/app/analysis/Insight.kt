package com.focuspulse.app.analysis

enum class InsightTone { GOOD, NEUTRAL, WARN }

data class Insight(
    val title: String,
    val message: String,
    val tone: InsightTone
)

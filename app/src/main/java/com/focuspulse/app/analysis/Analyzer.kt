package com.focuspulse.app.analysis

import com.focuspulse.app.data.AppUsageEntity
import com.focuspulse.app.usage.Category

object Analyzer {
    fun insights(
        usage: List<AppUsageEntity>,
        dailyLimitMinutes: Int,
        warnPercent: Int
    ): List<Insight> {
        if (usage.isEmpty()) {
            return listOf(Insight("No data yet", "Turn on usage access and wait a few minutes.", InsightTone.NEUTRAL))
        }
        val out = mutableListOf<Insight>()
        val limitMs = dailyLimitMinutes * 60_000L
        val totalMs = usage.sumOf { it.totalForegroundMs }
        val warnMs = limitMs * warnPercent / 100

        when {
            totalMs > limitMs -> out += Insight(
                "Daily limit exceeded",
                "You have used ${fmt(totalMs)} today, above your ${dailyLimitMinutes} min goal. Take a 20-minute break.",
                InsightTone.WARN
            )
            totalMs > warnMs -> out += Insight(
                "Getting close",
                "You are at ${fmt(totalMs)} of ${dailyLimitMinutes} min. Slow down.",
                InsightTone.NEUTRAL
            )
            else -> out += Insight(
                "On track",
                "Only ${fmt(totalMs)} used so far. Great discipline!",
                InsightTone.GOOD
            )
        }

        val top = usage.maxByOrNull { it.totalForegroundMs }
        if (top != null && top.totalForegroundMs > 30 * 60_000L) {
            val cat = runCatching { Category.valueOf(top.category) }.getOrDefault(Category.OTHER)
            val msg = when (cat) {
                Category.REELS -> "You are scrolling ${top.packageName} too much (${fmt(top.totalForegroundMs)}). Control it yourself."
                Category.SOCIAL -> "Social app ${top.packageName} used ${fmt(top.totalForegroundMs)}. Limit social time."
                Category.GAME -> "${top.packageName} used ${fmt(top.totalForegroundMs)}. Save gaming for later."
                Category.STUDY -> "${top.packageName} used ${fmt(top.totalForegroundMs)} — studying well, keep going!"
                Category.WORK -> "${top.packageName} used ${fmt(top.totalForegroundMs)} — productive session."
                Category.OTHER -> "${top.packageName} is your top app (${fmt(top.totalForegroundMs)})."
            }
            out += Insight("Top app", msg, if (cat == Category.REELS || cat == Category.GAME) InsightTone.WARN else InsightTone.GOOD)
        }

        val studyMs = usage.filter { it.category == Category.STUDY.name }.sumOf { it.totalForegroundMs }
        val reelsMs = usage.filter { it.category == Category.REELS.name }.sumOf { it.totalForegroundMs }
        if (studyMs > 0 && reelsMs > studyMs) {
            out += Insight(
                "Reels beat study",
                "You spent ${fmt(reelsMs)} on short-form vs ${fmt(studyMs)} on study. Flip the ratio.",
                InsightTone.WARN
            )
        }

        val countReels = usage.count { it.category == Category.REELS.name }
        if (countReels >= 3) {
            out += Insight(
                "Multiple reels apps",
                "You opened $countReels short-form apps today. Try blocking one of them in Settings.",
                InsightTone.WARN
            )
        }

        return out
    }

    fun categoryTotals(usage: List<AppUsageEntity>): Map<String, Long> =
        usage.groupBy { it.category }.mapValues { (_, v) -> v.sumOf { it.totalForegroundMs } }

    fun fmt(ms: Long): String {
        val totalMin = ms / 60_000L
        val h = totalMin / 60
        val m = totalMin % 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }
}

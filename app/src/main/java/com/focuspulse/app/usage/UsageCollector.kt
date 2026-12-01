package com.focuspulse.app.usage

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.Calendar

data class RawUsage(val packageName: String, val foregroundMs: Long)

object UsageCollector {
    fun todayStart(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun collectToday(context: Context): List<RawUsage> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = todayStart()
        val end = System.currentTimeMillis()
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end) ?: return emptyList()
        val map = HashMap<String, Long>()
        for (s in stats) {
            if (s.totalTimeInForeground <= 0) continue
            map[s.packageName] = (map[s.packageName] ?: 0L) + s.totalTimeInForeground
        }
        return map.map { (p, ms) -> RawUsage(p, ms) }
    }
}

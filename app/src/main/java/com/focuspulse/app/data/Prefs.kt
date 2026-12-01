package com.focuspulse.app.data

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("focuspulse", Context.MODE_PRIVATE)

    var dailyLimitMinutes: Int
        get() = sp.getInt("daily_limit", 180)
        set(v) = sp.edit().putInt("daily_limit", v).apply()

    var warnThresholdPercent: Int
        get() = sp.getInt("warn_pct", 80)
        set(v) = sp.edit().putInt("warn_pct", v).apply()

    var notificationsEnabled: Boolean
        get() = sp.getBoolean("notif", true)
        set(v) = sp.edit().putBoolean("notif", v).apply()

    var reelsBlockEnabled: Boolean
        get() = sp.getBoolean("reels_block", false)
        set(v) = sp.edit().putBoolean("reels_block", v).apply()

    var lastInsightEpochDay: Long
        get() = sp.getLong("last_insight_day", -1L)
        set(v) = sp.edit().putLong("last_insight_day", v).apply()
}

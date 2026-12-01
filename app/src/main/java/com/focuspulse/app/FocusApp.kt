package com.focuspulse.app

import android.app.Application
import com.focuspulse.app.data.AppDatabase
import com.focuspulse.app.data.Prefs
import com.focuspulse.app.data.UsageRepository

class FocusApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val prefs: Prefs by lazy { Prefs(this) }
    val repository: UsageRepository by lazy { UsageRepository(database.usageDao()) }
}

package com.focuspulse.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.focuspulse.app.FocusApp
import com.focuspulse.app.MainActivity
import com.focuspulse.app.R
import com.focuspulse.app.analysis.Analyzer
import com.focuspulse.app.analysis.InsightTone
import com.focuspulse.app.data.AppUsageEntity
import com.focuspulse.app.usage.AppClassifier
import com.focuspulse.app.usage.UsageCollector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

class FocusService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val channelId = "focuspulse_main"
    private val insightChannelId = "focuspulse_insights"
    private var lastInsightDay: Long = -1L

    override fun onCreate() {
        super.onCreate()
        createChannels()
        startForegroundCompat()
        val app = application as FocusApp
        lastInsightDay = app.prefs.lastInsightEpochDay
        scope.launch { loop() }
    }

    private fun startForegroundCompat() {
        val intent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("FocusPulse active")
            .setContentText("Tracking your daily screen time")
            .setOngoing(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Background", NotificationManager.IMPORTANCE_LOW)
            )
            nm.createNotificationChannel(
                NotificationChannel(insightChannelId, "Insights", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    private suspend fun loop() {
        val app = application as FocusApp
        while (scope.isActive) {
            try {
                collectAndPersist()
                maybeSendInsight()
            } catch (_: Throwable) {
            }
            delay(5 * 60_000L)
        }
    }

    private suspend fun collectAndPersist() {
        val app = application as FocusApp
        val day = UsageCollector.todayStart()
        val raw = UsageCollector.collectToday(this)
        val now = System.currentTimeMillis()
        for (r in raw) {
            val cat = AppClassifier.classify(r.packageName)
            app.repository.upsert(
                AppUsageEntity(
                    packageName = r.packageName,
                    dayEpoch = day,
                    totalForegroundMs = r.foregroundMs,
                    lastUpdated = now,
                    category = cat.name
                )
            )
        }
        app.repository.cleanup(day - 7L * 24 * 3600 * 1000)
    }

    private suspend fun maybeSendInsight() {
        val app = application as FocusApp
        if (!app.prefs.notificationsEnabled) return
        val today = UsageCollector.todayStart()
        if (today == lastInsightDay) return
        val cal = Calendar.getInstance()
        if (cal.get(Calendar.HOUR_OF_DAY) < 20) return
        val list = app.repository.dayList(today)
        if (list.isEmpty()) return
        val insights = Analyzer.insights(
            list,
            app.prefs.dailyLimitMinutes,
            app.prefs.warnThresholdPercent
        )
        val warn = insights.firstOrNull { it.tone == InsightTone.WARN } ?: insights.firstOrNull() ?: return
        val notif = NotificationCompat.Builder(this, insightChannelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(warn.title)
            .setContentText(warn.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(warn.message))
            .setAutoCancel(true)
            .build()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(1001, notif)
        lastInsightDay = today
        app.prefs.lastInsightEpochDay = today
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

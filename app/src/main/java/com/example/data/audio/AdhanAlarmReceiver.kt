package com.example.data.audio

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.model.Prayer
import com.example.data.preferences.AdhanPreferences

class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext

        when (action) {
            ACTION_STOP_ADHAN -> {
                AdhanPlaybackService.stop(appContext)
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                AdhanAlarmScheduler.rescheduleAll(appContext)
            }

            ACTION_PRAYER_ALARM -> {
                if (!AdhanPreferences.isAdhanEnabled(appContext)) {
                    return
                }

                val prayerId = intent.getStringExtra(AdhanPlaybackService.EXTRA_PRAYER_ID) ?: Prayer.DHUHR.id
                if (prayerId == Prayer.FAJR.id && !AdhanPreferences.isFajrAlarmEnabled(appContext)) {
                    AdhanAlarmScheduler.rescheduleAll(appContext)
                    return
                }

                val triggerTs = intent.getLongExtra(EXTRA_PRAYER_TIMESTAMP, 0L)
                val lastTriggered = AdhanPreferences.getLastTriggeredTimestamp(appContext)
                if (triggerTs > 0L && kotlin.math.abs(triggerTs - lastTriggered) < 45_000L) {
                    // Already triggered in foreground for this exact prayer time
                    AdhanAlarmScheduler.rescheduleAll(appContext)
                    return
                }

                if (triggerTs > 0L) {
                    AdhanPreferences.setLastTriggeredTimestamp(appContext, triggerTs)
                }

                val prayerTime = intent.getStringExtra(AdhanPlaybackService.EXTRA_PRAYER_TIME) ?: ""
                val selectedAdhan = AdhanPreferences.getSelectedAdhanName(appContext)

                val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wakeLock = try {
                    powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "prayontime:adhan_alarm")?.apply {
                        setReferenceCounted(false)
                        acquire(15_000L)
                    }
                } catch (_: Exception) {
                    null
                }

                try {
                    val serviceIntent = Intent(appContext, AdhanPlaybackService::class.java).apply {
                        this.action = AdhanPlaybackService.ACTION_PLAY
                        putExtra(AdhanPlaybackService.EXTRA_PRAYER_ID, prayerId)
                        putExtra(AdhanPlaybackService.EXTRA_PRAYER_TIME, prayerTime)
                        putExtra(AdhanPlaybackService.EXTRA_ADHAN_NAME, selectedAdhan)
                    }
                    ContextCompat.startForegroundService(appContext, serviceIntent)
                } catch (e: Exception) {
                    // If OS blocks background foreground service start (e.g., SCHEDULE_EXACT_ALARM denied),
                    // post notification on sound-enabled channel so bundled Adhan still sounds clearly.
                    Log.w(TAG, "Background FGS start restricted, posting Adhan-sound notification", e)
                    AdhanNotificationHelper.postNotification(
                        context = appContext,
                        prayerId = prayerId,
                        prayerTimeFormatted = prayerTime,
                        adhanName = selectedAdhan,
                        useFallbackSoundChannel = true
                    )
                } finally {
                    try {
                        if (wakeLock?.isHeld == true) {
                            wakeLock.release()
                        }
                    } catch (_: Exception) {
                    }
                }

                AdhanAlarmScheduler.rescheduleAll(appContext)
            }
        }
    }

    companion object {
        private const val TAG = "AdhanAlarmReceiver"
        const val ACTION_PRAYER_ALARM = "com.example.action.PRAYER_ALARM"
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        const val EXTRA_PRAYER_TIMESTAMP = "extra_prayer_timestamp"
    }
}

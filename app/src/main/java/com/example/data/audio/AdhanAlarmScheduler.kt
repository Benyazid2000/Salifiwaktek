package com.example.data.audio

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.MainActivity
import com.example.data.calculator.PrayerTimeCalculator
import com.example.data.model.Prayer
import com.example.data.preferences.AdhanPreferences
import java.util.Calendar
import java.util.Locale

object AdhanAlarmScheduler {

    private const val TAG = "AdhanAlarmScheduler"
    private val FARD_PRAYERS = listOf(
        Prayer.FAJR,
        Prayer.DHUHR,
        Prayer.ASR,
        Prayer.MAGHRIB,
        Prayer.ISHA
    )

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.applicationContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun rescheduleAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        cancelAll(appContext)

        if (!AdhanPreferences.isAdhanEnabled(appContext)) {
            return
        }

        val city = AdhanPreferences.getSavedCity(appContext)
        val method = AdhanPreferences.getSavedCalculationMethod(appContext)
        val isMoroccoGmtPlusOne = AdhanPreferences.isMoroccoGmtPlusOne(appContext)
        val manualOffset = AdhanPreferences.getManualOffsetMinutes(appContext)
        val effectiveTz = city.getEffectiveTimeZone(isMoroccoGmtPlusOne)
        val now = System.currentTimeMillis()

        val todayCal = Calendar.getInstance(effectiveTz)
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

        val todayRaw = PrayerTimeCalculator.calculateRaw(
            year = todayCal.get(Calendar.YEAR),
            month = todayCal.get(Calendar.MONTH) + 1,
            day = todayCal.get(Calendar.DAY_OF_MONTH),
            latitude = city.latitude,
            longitude = city.longitude,
            method = method,
            timeZone = effectiveTz
        )

        val tomorrowRaw = PrayerTimeCalculator.calculateRaw(
            year = tomorrowCal.get(Calendar.YEAR),
            month = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            latitude = city.latitude,
            longitude = city.longitude,
            method = method,
            timeZone = effectiveTz
        )

        val fajrEnabled = AdhanPreferences.isFajrAlarmEnabled(appContext)

        val showIntent = PendingIntent.getActivity(
            appContext,
            9001,
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        FARD_PRAYERS.forEachIndexed { index, prayer ->
            if (prayer == Prayer.FAJR && !fajrEnabled) {
                return@forEachIndexed
            }

            val todayPair = buildPrayerTimestamp(todayCal, todayRaw[prayer] ?: 12.0, manualOffset)
            val scheduled = if (todayPair.first > now + 2_000L) {
                todayPair
            } else {
                buildPrayerTimestamp(tomorrowCal, tomorrowRaw[prayer] ?: 12.0, manualOffset)
            }

            val triggerAtMillis = scheduled.first
            val timeFormatted = scheduled.second

            val intent = Intent(appContext, AdhanAlarmReceiver::class.java).apply {
                action = AdhanAlarmReceiver.ACTION_PRAYER_ALARM
                putExtra(AdhanPlaybackService.EXTRA_PRAYER_ID, prayer.id)
                putExtra(AdhanPlaybackService.EXTRA_PRAYER_TIME, timeFormatted)
                putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_TIMESTAMP, triggerAtMillis)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                REQUEST_CODE_BASE + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                val canExact = canScheduleExactAlarms(appContext)
                if (canExact) {
                    // setAlarmClock wakes device from Doze and guarantees background FGS launch exemption
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "Exact alarm rejected, falling back to setAndAllowWhileIdle", e)
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to schedule alarm for ${prayer.id}", e)
            }
        }
    }

    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        FARD_PRAYERS.forEachIndexed { index, _ ->
            val intent = Intent(appContext, AdhanAlarmReceiver::class.java).apply {
                action = AdhanAlarmReceiver.ACTION_PRAYER_ALARM
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                REQUEST_CODE_BASE + index,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    private fun buildPrayerTimestamp(
        baseDate: Calendar,
        rawHoursDecimal: Double,
        manualOffsetMinutes: Int
    ): Pair<Long, String> {
        val (hours, minutes) = PrayerTimeCalculator.extractHoursAndMinutes(rawHoursDecimal, manualOffsetMinutes)
        val cal = (baseDate.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val formatted = String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
        return cal.timeInMillis to formatted
    }

    private const val REQUEST_CODE_BASE = 8100
}

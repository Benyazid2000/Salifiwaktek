package com.example.data.audio

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Prayer

object AdhanNotificationHelper {

    const val CHANNEL_ID_SERVICE = "adhan_service_playback_v2"
    const val CHANNEL_ID_FALLBACK_SOUND = "adhan_alert_sound_v2"
    const val NOTIFICATION_ID = 7001

    private fun buildAdhanSoundUri(context: Context, rawResId: Int = R.raw.adhan_makkah): Uri {
        return Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath(rawResId.toString())
            .build()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // Channel 1: Silent notification used when AdhanPlaybackService plays MediaPlayer directly (avoids double sound)
            if (manager.getNotificationChannel(CHANNEL_ID_SERVICE) == null) {
                val serviceChannel = NotificationChannel(
                    CHANNEL_ID_SERVICE,
                    "تشغيل الأذان | Adhan Audio Service",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "إشعار تشغيل صوت الأذان بالخلفية"
                    setSound(null, null)
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(serviceChannel)
            }

            // Channel 2: Sound-enabled backup channel if OS blocks background foreground service start
            if (manager.getNotificationChannel(CHANNEL_ID_FALLBACK_SOUND) == null) {
                val alarmAttrs = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build()
                val soundChannel = NotificationChannel(
                    CHANNEL_ID_FALLBACK_SOUND,
                    "تنبيهات الأذان | Prayer Adhan Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تشغيل صوت الأذان وإشعارات أوقات الصلاة"
                    setSound(buildAdhanSoundUri(context), alarmAttrs)
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(soundChannel)
            }
        }
    }

    fun buildAdhanNotification(
        context: Context,
        prayerId: String,
        prayerTimeFormatted: String,
        adhanName: String,
        isArabic: Boolean = true,
        useFallbackSoundChannel: Boolean = false
    ): Notification {
        ensureChannel(context)

        val prayer = Prayer.values().firstOrNull { it.id == prayerId } ?: Prayer.DHUHR
        val title = if (isArabic) {
            "حان الآن وقت ${prayer.description}"
        } else {
            "Time for ${prayer.englishName} Prayer"
        }
        val body = if (prayerTimeFormatted.isNotBlank()) {
            "$adhanName • $prayerTimeFormatted"
        } else {
            adhanName
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            action = AdhanAlarmReceiver.ACTION_STOP_ADHAN
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopLabel = if (isArabic) "إيقاف الأذان" else "Stop Adhan"
        val channelId = if (useFallbackSoundChannel) CHANNEL_ID_FALLBACK_SOUND else CHANNEL_ID_SERVICE

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, stopLabel, stopPendingIntent)

        if (useFallbackSoundChannel) {
            builder.setSound(buildAdhanSoundUri(context, AdhanCatalog.getRawResId(adhanName)))
        } else {
            builder.setSilent(true)
        }

        return builder.build()
    }

    fun postNotification(
        context: Context,
        prayerId: String,
        prayerTimeFormatted: String,
        adhanName: String,
        useFallbackSoundChannel: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val notification = buildAdhanNotification(
            context = context,
            prayerId = prayerId,
            prayerTimeFormatted = prayerTimeFormatted,
            adhanName = adhanName,
            useFallbackSoundChannel = useFallbackSoundChannel
        )
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun cancelNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}

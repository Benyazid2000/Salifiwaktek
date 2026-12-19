package com.example.data.audio

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.ServiceCompat
import com.example.data.preferences.AdhanPreferences

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        if (!AdhanPreferences.isAdhanEnabled(this)) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val prayerId = intent?.getStringExtra(EXTRA_PRAYER_ID) ?: "dhuhr"
        val prayerTime = intent?.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val adhanName = intent?.getStringExtra(EXTRA_ADHAN_NAME)
            ?: AdhanPreferences.getSelectedAdhanName(this)

        val notification = AdhanNotificationHelper.buildAdhanNotification(
            context = this,
            prayerId = prayerId,
            prayerTimeFormatted = prayerTime,
            adhanName = adhanName,
            useFallbackSoundChannel = false
        )

        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }

        try {
            ServiceCompat.startForeground(
                this,
                AdhanNotificationHelper.NOTIFICATION_ID,
                notification,
                fgType
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unable to promote AdhanPlaybackService to foreground", e)
            AdhanNotificationHelper.postNotification(
                context = this,
                prayerId = prayerId,
                prayerTimeFormatted = prayerTime,
                adhanName = adhanName,
                useFallbackSoundChannel = true
            )
            stopSelf()
            return START_NOT_STICKY
        }

        startBundledAdhan(adhanName)
        return START_NOT_STICKY
    }

    private fun startBundledAdhan(adhanName: String) {
        releasePlayer()
        val rawResId = AdhanCatalog.getRawResId(adhanName)

        try {
            val afd = resources.openRawResourceFd(rawResId)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnPreparedListener { mp ->
                    if (AdhanPreferences.isAdhanEnabled(this@AdhanPlaybackService)) {
                        mp.start()
                    } else {
                        stopPlaybackAndSelf()
                    }
                }
                setOnCompletionListener {
                    stopPlaybackAndSelf()
                }
                setOnErrorListener { _, what, extra ->
                    Log.w(TAG, "Bundled Adhan playback error (what=$what, extra=$extra), trying stream fallback")
                    startStreamFallback(adhanName)
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to open bundled Adhan resource, trying stream fallback", e)
            startStreamFallback(adhanName)
        }
    }

    private fun startStreamFallback(adhanName: String) {
        releasePlayer()
        val url = AdhanCatalog.getAudioUrl(adhanName)

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(url)
                setOnPreparedListener { mp ->
                    if (AdhanPreferences.isAdhanEnabled(this@AdhanPlaybackService)) {
                        mp.start()
                    } else {
                        stopPlaybackAndSelf()
                    }
                }
                setOnCompletionListener {
                    stopPlaybackAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    playLocalRingtoneFallback()
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to initialize Adhan stream fallback, trying ringtone", e)
            playLocalRingtoneFallback()
        }
    }

    private fun playLocalRingtoneFallback() {
        releasePlayer()
        try {
            val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (fallbackUri == null) {
                stopPlaybackAndSelf()
                return
            }
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(this@AdhanPlaybackService, fallbackUri)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { stopPlaybackAndSelf() }
                setOnErrorListener { _, _, _ ->
                    stopPlaybackAndSelf()
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "Local fallback tone failed", e)
            stopPlaybackAndSelf()
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    private fun stopPlaybackAndSelf() {
        releasePlayer()
        AdhanNotificationHelper.cancelNotification(this)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AdhanPlaybackService"
        const val ACTION_PLAY = "com.example.action.PLAY_ADHAN"
        const val ACTION_STOP = "com.example.action.STOP_ADHAN"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_ADHAN_NAME = "extra_adhan_name"

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, AdhanPlaybackService::class.java))
            } catch (_: Exception) {
            }
            AdhanNotificationHelper.cancelNotification(context)
        }
    }
}

package com.example.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.data.repository.QuranData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerState(
    val currentSurah: Surah? = null,
    val currentReciter: Reciter = Reciter.AVAILABLE_RECITERS.first(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isAdhanPlaying: Boolean = false,
    val isAdhanBuffering: Boolean = false,
    val activeAdhanName: String? = null,
    val errorMessage: String? = null,
    val adhanErrorMessage: String? = null
)

class QuranAudioPlayer(private val context: Context) {

    private val TAG = "QuranAudioPlayer"
    private var mediaPlayer: MediaPlayer? = null
    private var adhanPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressJob: Job? = null

    init {
        // Default to Al-Fatiha
        _state.value = _state.value.copy(
            currentSurah = QuranData.getSurah(1)
        )
    }

    fun playSurah(surah: Surah, reciter: Reciter = _state.value.currentReciter) {
        stopAdhan()
        stopQuran()

        val audioUrl = reciter.getAudioUrl(surah.number)
        _state.value = _state.value.copy(
            currentSurah = surah,
            currentReciter = reciter,
            isBuffering = true,
            isPlaying = false,
            errorMessage = null,
            currentPositionMs = 0L,
            durationMs = 0L
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = true,
                        durationMs = mp.duration.toLong()
                    )
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                            mp.playbackParams = mp.playbackParams.setSpeed(_state.value.playbackSpeed)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to set playback speed", e)
                    }
                    mp.start()
                    startProgressTracker()
                }
                setOnCompletionListener {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        currentPositionMs = _state.value.durationMs
                    )
                    stopProgressTracker()
                    playNext()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "تعذر تشغيل التلاوة. يرجى التحقق من الاتصال بالإنترنت"
                    )
                    stopProgressTracker()
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MediaPlayer", e)
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "خطأ في تشغيل الصوت: ${e.localizedMessage}"
            )
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (_state.value.isBuffering) {
            stopQuran()
            return
        }
        if (player == null) {
            val surah = _state.value.currentSurah ?: QuranData.getSurah(1) ?: return
            playSurah(surah, _state.value.currentReciter)
            return
        }

        try {
            if (_state.value.isPlaying) {
                player.pause()
                _state.value = _state.value.copy(isPlaying = false)
                stopProgressTracker()
            } else {
                player.start()
                _state.value = _state.value.copy(isPlaying = true)
                startProgressTracker()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Toggle play/pause failed, restarting surah", e)
            val surah = _state.value.currentSurah ?: QuranData.getSurah(1) ?: return
            playSurah(surah, _state.value.currentReciter)
        }
    }

    fun seekTo(positionMs: Long) {
        mediaPlayer?.let { player ->
            try {
                player.seekTo(positionMs.toInt())
                _state.value = _state.value.copy(currentPositionMs = positionMs)
            } catch (e: Exception) {
                Log.e(TAG, "Seek failed", e)
            }
        }
    }

    fun setReciter(reciter: Reciter) {
        _state.value = _state.value.copy(currentReciter = reciter)
        val surah = _state.value.currentSurah
        if (surah != null && (_state.value.isPlaying || _state.value.isBuffering)) {
            playSurah(surah, reciter)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.value = _state.value.copy(playbackSpeed = speed)
        mediaPlayer?.let { player ->
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && player.isPlaying) {
                    player.playbackParams = player.playbackParams.setSpeed(speed)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Speed set failed", e)
            }
        }
    }

    fun playNext() {
        val current = _state.value.currentSurah ?: return
        val nextNumber = if (current.number < 114) current.number + 1 else 1
        QuranData.getSurah(nextNumber)?.let { nextSurah ->
            playSurah(nextSurah, _state.value.currentReciter)
        }
    }

    fun playPrevious() {
        val current = _state.value.currentSurah ?: return
        val prevNumber = if (current.number > 1) current.number - 1 else 114
        QuranData.getSurah(prevNumber)?.let { prevSurah ->
            playSurah(prevSurah, _state.value.currentReciter)
        }
    }

    fun stopQuran() {
        stopProgressTracker()
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping media player", e)
        } finally {
            mediaPlayer = null
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false
            )
        }
    }

    // --- ADHAN AUDIO ---
    fun playAdhan(adhanName: String = AdhanCatalog.DEFAULT_ADHAN_ID) {
        stopQuran()
        stopAdhan()

        _state.value = _state.value.copy(
            isAdhanBuffering = true,
            isAdhanPlaying = false,
            activeAdhanName = adhanName,
            adhanErrorMessage = null
        )

        val rawResId = AdhanCatalog.getRawResId(adhanName)
        try {
            val afd = context.resources.openRawResourceFd(rawResId)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnPreparedListener { mp ->
                    _state.value = _state.value.copy(
                        isAdhanBuffering = false,
                        isAdhanPlaying = true,
                        activeAdhanName = adhanName,
                        adhanErrorMessage = null
                    )
                    mp.start()
                }
                setOnCompletionListener {
                    stopAdhan()
                }
                setOnErrorListener { _, what, extra ->
                    Log.w(TAG, "Local Adhan playback error (what=$what, extra=$extra), trying stream fallback")
                    playAdhanFromStream(adhanName)
                    true
                }
            }
            adhanPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Unable to play local Adhan asset, trying online stream", e)
            playAdhanFromStream(adhanName)
        }
    }

    private fun playAdhanFromStream(adhanName: String) {
        val adhanUrl = AdhanCatalog.getAudioUrl(adhanName)
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setDataSource(adhanUrl)
                setOnPreparedListener { mp ->
                    _state.value = _state.value.copy(
                        isAdhanBuffering = false,
                        isAdhanPlaying = true,
                        activeAdhanName = adhanName,
                        adhanErrorMessage = null
                    )
                    mp.start()
                }
                setOnCompletionListener {
                    stopAdhan()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "Adhan stream error: what=$what, extra=$extra")
                    stopAdhan(errorMsg = "تعذر تشغيل الأذان. يرجى المحاولة مرة أخرى")
                    true
                }
            }
            adhanPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Adhan audio stream", e)
            stopAdhan(errorMsg = "تعذر تشغيل الأذان: ${e.localizedMessage ?: "خطأ في الاتصال"}")
        }
    }

    fun stopAdhan(errorMsg: String? = null) {
        try {
            adhanPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping adhan player", e)
        } finally {
            adhanPlayer = null
            _state.value = _state.value.copy(
                isAdhanPlaying = false,
                isAdhanBuffering = false,
                activeAdhanName = if (errorMsg == null) null else _state.value.activeAdhanName,
                adhanErrorMessage = errorMsg
            )
        }
    }

    fun clearQuranError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun clearAdhanError() {
        _state.value = _state.value.copy(adhanErrorMessage = null, activeAdhanName = null)
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive) {
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            _state.value = _state.value.copy(
                                currentPositionMs = player.currentPosition.toLong(),
                                durationMs = player.duration.toLong().coerceAtLeast(1L)
                            )
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopQuran()
        stopAdhan()
    }
}

package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class AudioPlayerController(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var bgmPlayer: MediaPlayer? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _totalDurationMs = MutableStateFlow(0L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs.asStateFlow()

    private val _voiceVolume = MutableStateFlow(1.0f)
    val voiceVolume: StateFlow<Float> = _voiceVolume.asStateFlow()

    private val _bgmVolume = MutableStateFlow(0.25f)
    val bgmVolume: StateFlow<Float> = _bgmVolume.asStateFlow()

    private val _isBgmEnabled = MutableStateFlow(true)
    val isBgmEnabled: StateFlow<Boolean> = _isBgmEnabled.asStateFlow()

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun loadAudioFile(file: File, durationMs: Long = 0L) {
        releaseVoicePlayer()
        if (!file.exists()) return

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                prepare()
                setVolume(_voiceVolume.value, _voiceVolume.value)

                setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPositionMs.value = 0L
                    stopProgressTracker()
                    bgmPlayer?.pause()
                    bgmPlayer?.seekTo(0)
                }
            }

            val actualDuration = if (mediaPlayer?.duration ?: 0 > 0) {
                mediaPlayer?.duration?.toLong() ?: durationMs
            } else durationMs

            _totalDurationMs.value = actualDuration
            _currentPositionMs.value = 0L
            _isPlaying.value = false
        } catch (e: Exception) {
            Log.e("AudioPlayerController", "Error loading audio file: ${e.message}")
        }
    }

    fun play() {
        mediaPlayer?.let { player ->
            try {
                player.start()
                _isPlaying.value = true
                startProgressTracker()

                if (_isBgmEnabled.value) {
                    bgmPlayer?.let { bgm ->
                        bgm.setVolume(_bgmVolume.value, _bgmVolume.value)
                        bgm.isLooping = true
                        bgm.start()
                    }
                }
            } catch (e: Exception) {
                Log.e("AudioPlayerController", "Play error: ${e.message}")
            }
        }
    }

    fun pause() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            }
        }
        bgmPlayer?.pause()
        _isPlaying.value = false
        stopProgressTracker()
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _totalDurationMs.value)
        mediaPlayer?.seekTo(clamped.toInt())
        _currentPositionMs.value = clamped
    }

    fun jumpForward5s() {
        val target = (_currentPositionMs.value + 5000L).coerceAtMost(_totalDurationMs.value)
        seekTo(target)
    }

    fun jumpBackward5s() {
        val target = (_currentPositionMs.value - 5000L).coerceAtLeast(0L)
        seekTo(target)
    }

    fun setVoiceVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        _voiceVolume.value = v
        mediaPlayer?.setVolume(v, v)
    }

    fun setBgmVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        _bgmVolume.value = v
        bgmPlayer?.setVolume(v, v)
    }

    fun toggleBgm(enabled: Boolean) {
        _isBgmEnabled.value = enabled
        if (!enabled) {
            bgmPlayer?.pause()
        } else if (_isPlaying.value) {
            bgmPlayer?.start()
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _isPlaying.value) {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        _currentPositionMs.value = player.currentPosition.toLong()
                    }
                }
                delay(40) // Smooth 25fps progress updates for waveform line
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releaseVoicePlayer() {
        stopProgressTracker()
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            // ignore
        }
        mediaPlayer = null
        _isPlaying.value = false
    }

    fun release() {
        releaseVoicePlayer()
        try {
            bgmPlayer?.stop()
            bgmPlayer?.release()
        } catch (e: Exception) {
            // ignore
        }
        bgmPlayer = null
        scope.cancel()
    }
}

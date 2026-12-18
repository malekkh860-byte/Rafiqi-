package com.example.quran

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

import com.example.data.AppLanguage

data class AudioPlaybackState(
    val activeSurahNumber: Int? = null,
    val reciter: QuranReciter = QuranReciter.ALAFASY,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val errorMessageEn: String? = null
) {
    fun localizedError(language: AppLanguage): String? =
        if (language == AppLanguage.ENGLISH) errorMessageEn else errorMessage
}

class QuranAudioPlayer(private val scope: CoroutineScope) {

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun togglePlaySurah(surahNumber: Int, reciter: QuranReciter = _state.value.reciter) {
        val current = _state.value
        if (current.activeSurahNumber == surahNumber && current.reciter == reciter && mediaPlayer != null) {
            if (current.isPlaying) {
                pause()
            } else if (!current.isPreparing) {
                resume()
            }
            return
        }
        startStreaming(surahNumber, reciter)
    }

    fun selectReciter(reciter: QuranReciter) {
        val activeSurah = _state.value.activeSurahNumber
        val wasPlaying = _state.value.isPlaying || _state.value.isPreparing
        _state.update { it.copy(reciter = reciter, errorMessage = null, errorMessageEn = null) }
        if (activeSurah != null && wasPlaying) {
            startStreaming(activeSurah, reciter)
        }
    }

    private fun startStreaming(surahNumber: Int, reciter: QuranReciter) {
        releasePlayer()
        _state.update {
            it.copy(
                activeSurahNumber = surahNumber,
                reciter = reciter,
                isPreparing = true,
                isPlaying = false,
                currentPositionMs = 0,
                durationMs = 0,
                errorMessage = null,
                errorMessageEn = null
            )
        }

        val url = reciter.audioUrlForSurah(surahNumber)
        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.start()
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = true,
                        durationMs = mp.duration.coerceAtLeast(0),
                        errorMessage = null,
                        errorMessageEn = null
                    )
                }
                startProgressLoop()
            }
            setOnCompletionListener {
                progressJob?.cancel()
                _state.update {
                    it.copy(isPlaying = false, currentPositionMs = 0)
                }
            }
            setOnErrorListener { _, _, _ ->
                progressJob?.cancel()
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = false,
                        errorMessage = "تعذر تشغيل التلاوة. تأكد من الاتصال بالإنترنت.",
                        errorMessageEn = "Unable to play recitation. Please check your internet connection."
                    )
                }
                true
            }
        }
        mediaPlayer = player
        runCatching {
            player.setDataSource(url)
            player.prepareAsync()
        }.onFailure {
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "تعذر الاتصال بخادم التلاوة الصوتية.",
                    errorMessageEn = "Unable to connect to the audio recitation server."
                )
            }
        }
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
        progressJob?.cancel()
        _state.update { it.copy(isPlaying = false) }
    }

    fun resume() {
        runCatching {
            mediaPlayer?.start()
            _state.update { it.copy(isPlaying = true, errorMessage = null, errorMessageEn = null) }
            startProgressLoop()
        }
    }

    fun seekTo(positionMs: Int) {
        runCatching {
            mediaPlayer?.seekTo(positionMs.coerceAtLeast(0))
            _state.update { it.copy(currentPositionMs = positionMs.coerceAtLeast(0)) }
        }
    }

    fun stop() {
        releasePlayer()
        _state.update {
            it.copy(
                activeSurahNumber = null,
                isPreparing = false,
                isPlaying = false,
                currentPositionMs = 0,
                durationMs = 0,
                errorMessage = null,
                errorMessageEn = null
            )
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    runCatching {
                        _state.update {
                            it.copy(
                                currentPositionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    }
                }
                delay(500)
            }
        }
    }

    fun releasePlayer() {
        progressJob?.cancel()
        progressJob = null
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}

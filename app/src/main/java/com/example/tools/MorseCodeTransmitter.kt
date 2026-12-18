package com.example.tools

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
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

data class MorseTransmissionState(
    val isTransmitting: Boolean = false,
    val isLightOn: Boolean = false,
    val hasHardwareFlash: Boolean = false,
    val encodedMorse: String = "",
    val activeSymbolIndex: Int = -1,
    val statusNote: String? = null
)

class MorseCodeTransmitter(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val flashCameraId: String? = findFlashCameraId()
    private var txJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    private val _state = MutableStateFlow(
        MorseTransmissionState(hasHardwareFlash = flashCameraId != null)
    )
    val state: StateFlow<MorseTransmissionState> = _state.asStateFlow()

    private fun findFlashCameraId(): String? {
        val cm = cameraManager ?: return null
        return runCatching {
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun encodeText(input: String): String {
        return input.trim().uppercase().mapNotNull { ch ->
            when {
                ch == ' ' -> "/"
                morseMap.containsKey(ch) -> morseMap[ch]
                else -> null
            }
        }.joinToString(" ")
    }

    fun startTransmission(
        input: String,
        wpm: Int,
        useAudioBeep: Boolean,
        repeatLoop: Boolean
    ) {
        stopTransmission()
        val encoded = encodeText(input)
        if (encoded.isEmpty()) {
            _state.update { it.copy(encodedMorse = "", statusNote = "أدخل نصاً عربياً أو إنجليزياً أو أرقاماً للإرسال") }
            return
        }

        val unitMs = (1200L / wpm.coerceIn(5, 25)).coerceAtLeast(45L)
        if (useAudioBeep) {
            runCatching { toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65) }
        }

        txJob = scope.launch(Dispatchers.Main) {
            _state.update {
                it.copy(
                    isTransmitting = true,
                    encodedMorse = encoded,
                    activeSymbolIndex = -1,
                    statusNote = if (flashCameraId != null) {
                        "جاري الإرسال عبر مصباح الهاتف والشاشة"
                    } else {
                        "لا يتوفر فلاش خلفي — جاري الإرسال عبر نبض الشاشة"
                    }
                )
            }
            try {
                do {
                    for (idx in encoded.indices) {
                        if (!isActive) break
                        _state.update { it.copy(activeSymbolIndex = idx) }
                        when (encoded[idx]) {
                            '.' -> {
                                pulseOn(unitMs, useAudioBeep)
                                delay(unitMs) // inter-element gap
                            }
                            '-' -> {
                                pulseOn(unitMs * 3, useAudioBeep)
                                delay(unitMs)
                            }
                            ' ' -> {
                                delay(unitMs * 2) // plus 1 from element = 3 units
                            }
                            '/' -> {
                                delay(unitMs * 4) // word gap
                            }
                        }
                    }
                    if (repeatLoop && isActive) {
                        delay(unitMs * 7)
                    }
                } while (repeatLoop && isActive)
            } finally {
                setTorch(false)
                releaseTone()
                _state.update {
                    it.copy(
                        isTransmitting = false,
                        isLightOn = false,
                        activeSymbolIndex = -1
                    )
                }
            }
        }
    }

    private suspend fun pulseOn(durationMs: Long, useAudioBeep: Boolean) {
        setTorch(true)
        _state.update { it.copy(isLightOn = true) }
        if (useAudioBeep) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, durationMs.toInt()) }
        }
        delay(durationMs)
        setTorch(false)
        _state.update { it.copy(isLightOn = false) }
    }

    fun stopTransmission() {
        txJob?.cancel()
        txJob = null
        setTorch(false)
        releaseTone()
        _state.update {
            it.copy(
                isTransmitting = false,
                isLightOn = false,
                activeSymbolIndex = -1
            )
        }
    }

    private fun setTorch(enabled: Boolean) {
        val id = flashCameraId ?: return
        runCatching { cameraManager?.setTorchMode(id, enabled) }
    }

    private fun releaseTone() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    companion object {
        private val morseMap = mapOf(
            // Latin
            'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
            'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
            'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
            'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
            'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
            'Z' to "--..",
            // Digits
            '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
            '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
            // Standard International Arabic Morse Code
            'ا' to ".-", 'أ' to ".-", 'إ' to ".-", 'آ' to ".-",
            'ب' to "-...", 'ت' to "-", 'ث' to "-.-.", 'ج' to ".---",
            'ح' to "....", 'خ' to "---", 'د' to "-..", 'ذ' to "--..",
            'ر' to ".-.", 'ز' to "---.", 'س' to "...", 'ش' to "----",
            'ص' to "-..-", 'ض' to "...-", 'ط' to "..-", 'ظ' to "-.--",
            'ع' to ".-.-", 'غ' to "--.", 'ف' to "..-.", 'ق' to "--.-",
            'ك' to "-.-", 'ل' to ".-..", 'م' to "--", 'ن' to "-.",
            'ه' to "..-..", 'ة' to "..-..", 'و' to ".--", 'ؤ' to ".--",
            'ي' to "..", 'ى' to "..", 'ئ' to "..", 'ء' to "."
        )
    }
}

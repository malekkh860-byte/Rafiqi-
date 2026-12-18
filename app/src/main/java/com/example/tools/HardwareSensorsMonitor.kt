package com.example.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.sqrt

data class CompassReading(
    val hasHardwareCompass: Boolean = false,
    val azimuthDegrees: Float = 0f,
    val accuracyLabel: String = "غير متاح",
    val accuracyLabelEn: String = "Unavailable"
) {
    fun localizedAccuracy(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) accuracyLabelEn else accuracyLabel
}

data class MetalReading(
    val hasMagnetometer: Boolean = false,
    val magnitudeMicroTesla: Float = 0f,
    val baselineMicroTesla: Float = 45f,
    val peakMicroTesla: Float = 0f,
    val deltaMicroTesla: Float = 0f,
    val history: List<Float> = emptyList()
)

data class LightReading(
    val hasLightSensor: Boolean = false,
    val lux: Float = 0f,
    val minLux: Float = 0f,
    val maxLux: Float = 0f,
    val conditionArabic: String = "",
    val conditionEnglish: String = "",
    val history: List<Float> = emptyList()
) {
    fun localizedCondition(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) conditionEnglish else conditionArabic
}

class HardwareSensorsMonitor(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magneticSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val _compass = MutableStateFlow(
        CompassReading(hasHardwareCompass = rotationSensor != null || (accelSensor != null && magneticSensor != null))
    )
    val compass: StateFlow<CompassReading> = _compass.asStateFlow()

    private val _metal = MutableStateFlow(
        MetalReading(hasMagnetometer = magneticSensor != null)
    )
    val metal: StateFlow<MetalReading> = _metal.asStateFlow()

    private val _light = MutableStateFlow(
        LightReading(hasLightSensor = lightSensor != null)
    )
    val light: StateFlow<LightReading> = _light.asStateFlow()

    private var compassActive = false
    private var metalActive = false
    private var lightActive = false

    private val accelValues = FloatArray(3)
    private val magValues = FloatArray(3)
    private var hasAccelSample = false
    private var hasMagSample = false
    private var smoothedAzimuth = 0f
    private var lastAlertTimeMs = 0L

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_ROTATION_VECTOR -> {
                    if (!compassActive) return
                    val rotMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                    updateSmoothedCompass(rawDeg)
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    System.arraycopy(event.values, 0, accelValues, 0, 3)
                    hasAccelSample = true
                    if (compassActive && rotationSensor == null && hasMagSample) {
                        computeFallbackCompass()
                    }
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    System.arraycopy(event.values, 0, magValues, 0, 3)
                    hasMagSample = true
                    if (compassActive && rotationSensor == null && hasAccelSample) {
                        computeFallbackCompass()
                    }
                    if (metalActive) {
                        val mag = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                        updateMetalReading(mag)
                    }
                }
                Sensor.TYPE_LIGHT -> {
                    if (!lightActive) return
                    updateLightReading(event.values[0])
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
                val (arLabel, enLabel) = when (accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة عالية" to "High Accuracy"
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة" to "Medium Accuracy"
                    SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "دقة منخفضة — حرّك الهاتف على شكل ∞" to "Low Accuracy — Wave phone in a figure-8"
                    else -> "معايرة مطلوبة" to "Calibration Required"
                }
                _compass.update { it.copy(accuracyLabel = arLabel, accuracyLabelEn = enLabel) }
            }
        }
    }

    private fun computeFallbackCompass() {
        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, accelValues, magValues)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(r, orientation)
            val rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            updateSmoothedCompass(rawDeg)
        }
    }

    private fun updateSmoothedCompass(targetDeg: Float) {
        var diff = targetDeg - smoothedAzimuth
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        smoothedAzimuth = ((smoothedAzimuth + 0.18f * diff) + 360f) % 360f
        _compass.update { it.copy(azimuthDegrees = smoothedAzimuth) }
    }

    private fun updateMetalReading(mag: Float) {
        val now = System.currentTimeMillis()
        _metal.update { prev ->
            val delta = kotlin.math.abs(mag - prev.baselineMicroTesla)
            if (delta > 35f && now - lastAlertTimeMs > 600L) {
                lastAlertTimeMs = now
                triggerShortVibration()
            }
            val nextHistory = (prev.history + mag).takeLast(50)
            prev.copy(
                magnitudeMicroTesla = mag,
                peakMicroTesla = maxOf(prev.peakMicroTesla, mag),
                deltaMicroTesla = delta,
                history = nextHistory
            )
        }
    }

    private fun updateLightReading(lux: Float) {
        val (arCond, enCond) = when {
            lux < 10f -> "ظلام أو إضاءة خافتة جداً" to "Darkness or very dim light"
            lux < 80f -> "إضاءة ليلية هادئة" to "Calm night lighting"
            lux < 350f -> "إضاءة منزلية مريحة" to "Comfortable indoor lighting"
            lux < 1500f -> "غرفة مضاءة جيداً / مكتب" to "Well-lit room / office"
            lux < 10000f -> "ضوء نهار غير مباشر" to "Indirect daylight"
            else -> "أشعة شمس مباشرة ساطعة" to "Bright direct sunlight"
        }
        _light.update { prev ->
            val firstSample = prev.history.isEmpty()
            val minL = if (firstSample) lux else minOf(prev.minLux, lux)
            val maxL = if (firstSample) lux else maxOf(prev.maxLux, lux)
            prev.copy(
                lux = lux,
                minLux = minL,
                maxLux = maxL,
                conditionArabic = arCond,
                conditionEnglish = enCond,
                history = (prev.history + lux).takeLast(50)
            )
        }
    }

    private fun triggerShortVibration() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(40)
            }
        }
    }

    fun startCompass() {
        if (compassActive) return
        compassActive = true
        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magneticSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    fun stopCompass() {
        if (!compassActive) return
        compassActive = false
        syncRegistrations()
    }

    fun startMetal() {
        if (metalActive) return
        metalActive = true
        magneticSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stopMetal() {
        if (!metalActive) return
        metalActive = false
        syncRegistrations()
    }

    fun calibrateMetalBaseline() {
        _metal.update {
            val base = if (it.magnitudeMicroTesla > 0f) it.magnitudeMicroTesla else 45f
            it.copy(baselineMicroTesla = base, peakMicroTesla = base, deltaMicroTesla = 0f)
        }
    }

    fun startLight() {
        if (lightActive) return
        lightActive = true
        lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stopLight() {
        if (!lightActive) return
        lightActive = false
        syncRegistrations()
    }

    fun stopAll() {
        compassActive = false
        metalActive = false
        lightActive = false
        sensorManager.unregisterListener(listener)
    }

    private fun syncRegistrations() {
        sensorManager.unregisterListener(listener)
        if (compassActive) {
            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                magneticSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            }
        }
        if (metalActive) {
            magneticSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
        if (lightActive) {
            lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }
}

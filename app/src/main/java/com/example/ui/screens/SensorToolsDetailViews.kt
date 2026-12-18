package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.tools.CompassReading
import com.example.tools.LightReading
import com.example.tools.MetalReading
import com.example.tools.MorseTransmissionState
import com.example.tools.QiblaAndSolarMath
import com.example.ui.RafeeqiUiState
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassAndQiblaView(
    uiState: RafeeqiUiState,
    reading: CompassReading,
    onSetActive: (Boolean) -> Unit,
    onRefreshLocation: () -> Boolean,
    onUseGovernorateLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val context = LocalContext.current
    var locationNote by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val found = onRefreshLocation()
            locationNote = if (found) {
                localize(appLang, "تم تحديث الإحداثيات من موقع الجهاز", "Coordinates updated from device location")
            } else {
                localize(appLang, "تعذر قراءة آخر موقع، يتم استخدام موقع المحافظة", "Unable to read device location; using governorate")
            }
        } else {
            locationNote = localize(appLang, "تم الرفض — يتم الحساب حسب إحداثيات المحافظة المختارة", "Permission denied — using selected governorate coordinates")
        }
    }

    DisposableEffect(Unit) {
        onSetActive(true)
        onDispose { onSetActive(false) }
    }

    val coords = uiState.activeCoordinates(appLang)
    val style = uiState.preferences.numeralStyle
    val qiblaBearing = remember(coords) {
        QiblaAndSolarMath.qiblaBearingDegrees(coords.latitude, coords.longitude)
    }
    val distanceKm = remember(coords) {
        QiblaAndSolarMath.distanceToKaabaKm(coords.latitude, coords.longitude)
    }
    val (solarAzimuth, solarElevation) = remember(coords) {
        QiblaAndSolarMath.currentSolarPosition(coords.latitude, coords.longitude)
    }

    val headingDeg = if (reading.hasHardwareCompass) reading.azimuthDegrees.toDouble() else 0.0
    val relativeQibla = ((qiblaBearing - headingDeg) + 360.0) % 360.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (reading.hasHardwareCompass) {
                                tr("بوصلة الحساسات والقبلة", "Sensor Compass & Qibla")
                            } else {
                                tr("بوصلة الموقع والشمس (بدون حساس مغناطيسي)", "Location & Solar Compass (No Magnetometer)")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    CompassDialCanvas(
                        compassHeading = if (reading.hasHardwareCompass) reading.azimuthDegrees else 0f,
                        qiblaBearing = qiblaBearing.toFloat(),
                        solarAzimuth = solarAzimuth.toFloat(),
                        showSunMarker = !reading.hasHardwareCompass || solarElevation > 0.0
                    )

                    if (reading.hasHardwareCompass) {
                        Text(
                            text = "${tr("الاتجاه الحالي", "Heading")}: ${SyrianCalendarEngine.formatDigits(reading.azimuthDegrees.toInt(), style)}° (${QiblaAndSolarMath.cardinalDirection(reading.azimuthDegrees.toDouble(), appLang)})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${tr("القبلة على زاوية", "Qibla bearing")} ${SyrianCalendarEngine.formatDigits(qiblaBearing.toInt(), style)}° • ${reading.localizedAccuracy(appLang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (relativeQibla < 8.0 || relativeQibla > 352.0) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = tr("أنت متجه نحو القبلة الآن", "Facing Qibla Now"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.WbSunny,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr("توجيه القبلة عبر الموقع والشمس", "Solar & Location Qibla Guide"),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                val qDeg = SyrianCalendarEngine.formatDigits(qiblaBearing.toInt(), style)
                                val qDir = QiblaAndSolarMath.cardinalDirection(qiblaBearing, appLang)
                                val sDeg = SyrianCalendarEngine.formatDigits(solarAzimuth.toInt(), style)
                                val sDir = QiblaAndSolarMath.cardinalDirection(solarAzimuth, appLang)
                                Text(
                                    text = tr(
                                        "لا يحتوي هذا الجهاز على حساس مغناطيسي. زاوية القبلة من ${coords.localizedSource(appLang)} هي $qDeg° ($qDir)، وزاوية الشمس الآن $sDeg° ($sDir).",
                                        "No magnetometer detected. From ${coords.localizedSource(appLang)}, Qibla is at $qDeg° ($qDir) and the Sun is currently at $sDeg° ($sDir)."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Text(
                        text = "${tr("المسافة إلى مكة المكرمة", "Distance to Makkah")}: ${SyrianCalendarEngine.formatDigits(distanceKm, style)} ${tr("كم", "km")}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Location Source Controls
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${tr("مصدر الموقع", "Location Source")}: ${coords.localizedSource(appLang)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${tr("خط العرض", "Lat")}: ${"%.3f".format(java.util.Locale.US, coords.latitude)} | ${tr("خط الطول", "Lng")}: ${"%.3f".format(java.util.Locale.US, coords.longitude)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val found = onRefreshLocation()
                                    locationNote = if (found) {
                                        localize(appLang, "تم تحديث الإحداثيات من موقع الجهاز", "Coordinates updated from device location")
                                    } else {
                                        localize(appLang, "تعذر قراءة آخر موقع، يتم استخدام موقع المحافظة", "Unable to read device location; using governorate")
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("compass_gps_button")
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("تحديد موقعي", "Use My Location"))
                        }
                        if (uiState.customCoordinates != null) {
                            OutlinedButton(
                                onClick = {
                                    onUseGovernorateLocation()
                                    locationNote = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(tr("المحافظة", "Governorate"))
                            }
                        }
                    }
                    locationNote?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassDialCanvas(
    compassHeading: Float,
    qiblaBearing: Float,
    solarAzimuth: Float,
    showSunMarker: Boolean
) {
    val emerald = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val crimson = MaterialTheme.colorScheme.tertiary
    val ringBg = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = Modifier.size(230.dp)) {
        val radius = size.minDimension / 2f - 10f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = ringBg.copy(alpha = 0.45f), radius = radius, center = center)
        drawCircle(color = gold, radius = radius, center = center, style = Stroke(width = 4f))

        rotate(degrees = -compassHeading, pivot = center) {
            // Tick marks every 30 degrees
            for (deg in 0 until 360 step 30) {
                val rad = Math.toRadians((deg - 90).toDouble())
                val inner = if (deg % 90 == 0) radius - 18f else radius - 10f
                val start = Offset(
                    center.x + inner * cos(rad).toFloat(),
                    center.y + inner * sin(rad).toFloat()
                )
                val end = Offset(
                    center.x + radius * cos(rad).toFloat(),
                    center.y + radius * sin(rad).toFloat()
                )
                drawLine(
                    color = if (deg == 0) crimson else gold,
                    start = start,
                    end = end,
                    strokeWidth = if (deg % 90 == 0) 4f else 2f
                )
            }

            // North needle (red)
            val northPath = Path().apply {
                moveTo(center.x, center.y - radius + 22f)
                lineTo(center.x - 10f, center.y)
                lineTo(center.x + 10f, center.y)
                close()
            }
            drawPath(northPath, color = crimson)

            // South needle
            val southPath = Path().apply {
                moveTo(center.x, center.y + radius - 22f)
                lineTo(center.x - 10f, center.y)
                lineTo(center.x + 10f, center.y)
                close()
            }
            drawPath(southPath, color = emerald.copy(alpha = 0.45f))

            // Qibla pointer (emerald & gold)
            val qRad = Math.toRadians((qiblaBearing - 90f).toDouble())
            val qEnd = Offset(
                center.x + (radius - 26f) * cos(qRad).toFloat(),
                center.y + (radius - 26f) * sin(qRad).toFloat()
            )
            drawLine(
                color = emerald,
                start = center,
                end = qEnd,
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawCircle(color = gold, radius = 11f, center = qEnd)

            // Solar Azimuth dot
            if (showSunMarker) {
                val sRad = Math.toRadians((solarAzimuth - 90f).toDouble())
                val sPos = Offset(
                    center.x + (radius - 16f) * cos(sRad).toFloat(),
                    center.y + (radius - 16f) * sin(sRad).toFloat()
                )
                drawCircle(color = Color(0xFFFFB300), radius = 9f, center = sPos)
            }
        }

        drawCircle(color = gold, radius = 8f, center = center)
    }
}

@Composable
fun MorseTorchView(
    state: MorseTransmissionState,
    numeralStyle: NumeralStyle,
    encodePreview: (String) -> String,
    onStart: (String, Int, Boolean, Boolean) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("SOS") }
    var wpm by remember { mutableIntStateOf(12) }
    var useAudio by remember { mutableStateOf(true) }
    var repeatLoop by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { onStop() }
    }

    val previewCode = remember(inputText) { encodePreview(inputText) }
    val beaconColor by animateColorAsState(
        targetValue = if (state.isLightOn) Color(0xFFFFEB8A) else MaterialTheme.colorScheme.surfaceVariant,
        label = "morse_beacon"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Visual Beacon synced with Hardware Flash
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(beaconColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isLightOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                            contentDescription = tr("إشارة المصباح", "Torch Signal"),
                            tint = if (state.isLightOn) Color(0xFF3D2B05) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Text(
                        text = if (state.hasHardwareFlash) {
                            tr(
                                "المصباح الخلفي متاح — البث متزامن مع الفلاش والشاشة",
                                "Back flash available — synced with torch LED & screen beacon"
                            )
                        } else {
                            tr(
                                "لا يوجد فلاش خلفي — سيتم البث ضوئياً عبر الشاشة",
                                "No hardware flash — broadcasting via screen beacon"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text(tr("النص المراد إرساله (عربي أو إنجليزي)", "Text to transmit (Arabic or English)")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("morse_text_input")
                    )

                    val appLang = LocalAppLanguage.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = if (appLang == com.example.data.AppLanguage.ENGLISH) {
                            listOf("SOS", "HELLO", "SYRIA")
                        } else {
                            listOf("SOS", "أهلا", "دمشق")
                        }
                        presets.forEach { preset ->
                            FilterChip(
                                selected = inputText == preset,
                                onClick = { inputText = preset },
                                label = { Text(preset) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }

                    // Encoded Morse Preview
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = previewCode.ifBlank { "—" },
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    // WPM Slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${tr("سرعة الإرسال", "Speed")}: ${SyrianCalendarEngine.formatDigits(wpm, numeralStyle)} ${tr("كلمة/دقيقة", "WPM")}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = wpm.toFloat(),
                            onValueChange = { wpm = it.toInt() },
                            valueRange = 5f..22f
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("نغمة صوتية مرافقة", "Audio Side-Tone"), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = useAudio, onCheckedChange = { useAudio = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("تكرار الإرسال تلقائياً", "Auto Repeat"), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = repeatLoop, onCheckedChange = { repeatLoop = it })
                    }

                    Button(
                        onClick = {
                            if (state.isTransmitting) onStop()
                            else onStart(inputText, wpm, useAudio, repeatLoop)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isTransmitting) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("morse_transmit_button")
                    ) {
                        Text(if (state.isTransmitting) tr("إيقاف الإرسال", "Stop Transmission") else tr("بدء الإرسال الضوئي", "Start Light Broadcast"))
                    }
                }
            }
        }
    }
}

@Composable
fun MetalDetectorView(
    reading: MetalReading,
    numeralStyle: NumeralStyle,
    onSetActive: (Boolean) -> Unit,
    onCalibrate: () -> Unit,
    modifier: Modifier = Modifier
) {
    DisposableEffect(Unit) {
        onSetActive(true)
        onDispose { onSetActive(false) }
    }

    val delta = reading.deltaMicroTesla
    val statusText = when {
        !reading.hasMagnetometer -> tr("لا يتوفر حساس مغناطيسي في هذا الجهاز", "No magnetometer sensor on this device")
        delta < 12f -> tr("مجال أرضي طبيعي", "Normal Ambient Field")
        delta < 35f -> tr("اقتراب من مجال مغناطيسي أو معدن", "Ferrous Metal or Field Nearby")
        else -> tr("كشف قوي لمعدن حديدي أو مغناطيس!", "Strong Metal / Magnet Detected!")
    }
    val statusColor = when {
        delta >= 35f -> MaterialTheme.colorScheme.tertiary
        delta >= 12f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Sensors, contentDescription = null, tint = statusColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor
                        )
                    }

                    Text(
                        text = "${SyrianCalendarEngine.formatDigits("%.1f".format(java.util.Locale.US, reading.magnitudeMicroTesla), numeralStyle)} µT",
                        style = MaterialTheme.typography.displayMedium,
                        color = statusColor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            label = tr("خط الأساس", "Baseline"),
                            value = "${SyrianCalendarEngine.formatDigits("%.1f".format(java.util.Locale.US, reading.baselineMicroTesla), numeralStyle)} µT",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = tr("الذروة", "Peak"),
                            value = "${SyrianCalendarEngine.formatDigits("%.1f".format(java.util.Locale.US, reading.peakMicroTesla), numeralStyle)} µT",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = tr("التغيّر", "Delta"),
                            value = "+${SyrianCalendarEngine.formatDigits("%.1f".format(java.util.Locale.US, delta), numeralStyle)}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LiveWaveformCanvas(
                        samples = reading.history,
                        lineColor = statusColor,
                        minSpan = 20f
                    )

                    Button(
                        onClick = onCalibrate,
                        enabled = reading.hasMagnetometer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("metal_calibrate_button")
                    ) {
                        Text(tr("معايرة خط الأساس الآن", "Calibrate Baseline Now"))
                    }
                }
            }
        }
    }
}

@Composable
fun LightMeterView(
    reading: LightReading,
    numeralStyle: NumeralStyle,
    onSetActive: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    DisposableEffect(Unit) {
        onSetActive(true)
        onDispose { onSetActive(false) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LightMode, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (reading.hasLightSensor) {
                                reading.localizedCondition(appLang).ifBlank {
                                    tr("بانتظار قراءة الحساس...", "Waiting for sensor reading...")
                                }
                            } else {
                                tr("لا يتوفر حساس إضاءة في هذا الجهاز", "No light sensor on this device")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = "${SyrianCalendarEngine.formatDigits(reading.lux.toInt(), numeralStyle)} Lux",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            label = tr("الحد الأدنى", "Min"),
                            value = "${SyrianCalendarEngine.formatDigits(reading.minLux.toInt(), numeralStyle)} Lux",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = tr("الحد الأعلى", "Max"),
                            value = "${SyrianCalendarEngine.formatDigits(reading.maxLux.toInt(), numeralStyle)} Lux",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LiveWaveformCanvas(
                        samples = reading.history,
                        lineColor = MaterialTheme.colorScheme.secondary,
                        minSpan = 50f
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LiveWaveformCanvas(
    samples: List<Float>,
    lineColor: Color,
    minSpan: Float
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
    ) {
        drawLine(
            color = gridColor,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.5f
        )
        if (samples.size < 2) return@Canvas
        val minVal = samples.minOrNull() ?: 0f
        val maxVal = samples.maxOrNull() ?: minSpan
        val span = (maxVal - minVal).coerceAtLeast(minSpan)
        val stepX = size.width / (samples.size - 1).coerceAtLeast(1)

        val path = Path()
        samples.forEachIndexed { idx, v ->
            val x = idx * stepX
            val normalized = ((v - minVal) / span).coerceIn(0f, 1f)
            val y = size.height - 12f - normalized * (size.height - 24f)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

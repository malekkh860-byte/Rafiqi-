package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.ui.RafeeqiUiState
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr
import kotlin.math.PI
import kotlin.math.cos

@Composable
fun CrescentObservatoryView(
    uiState: RafeeqiUiState,
    onStepDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val report = uiState.lunarReport
    val style = uiState.preferences.numeralStyle
    val info = uiState.almanacInfo

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Night-sky Damascene Crescent Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Color(0xFF13221A)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF1F3E2D), Color(0xFF0E1B14))
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onStepDay(-1) },
                                modifier = Modifier.testTag("crescent_prev_day")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                    contentDescription = tr("اليوم السابق", "Previous Day"),
                                    tint = Color(0xFFE5C165)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${SyrianCalendarEngine.formatDigits(info.hijri.day, style)} ${info.hijri.monthName} ${SyrianCalendarEngine.formatDigits(info.hijri.year, style)} ${tr("هـ", "AH")}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFE5C165)
                                )
                                Text(
                                    text = "${SyrianCalendarEngine.formatDigits(info.gregorian.day, style)} ${info.syriacMonthName} ${SyrianCalendarEngine.formatDigits(info.gregorian.year, style)} ${tr("م", "AD")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD5D0C5)
                                )
                            }
                            IconButton(
                                onClick = { onStepDay(1) },
                                modifier = Modifier.testTag("crescent_next_day")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                    contentDescription = tr("اليوم التالي", "Next Day"),
                                    tint = Color(0xFFE5C165)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        LargeMoonDiscCanvas(lunarAgeDays = report.lunarAgeDays)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = report.phaseName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFBF7EE)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val daysNum = SyrianCalendarEngine.formatDigits(report.lunarAgeDays.toInt(), style)
                        val hoursNum = SyrianCalendarEngine.formatDigits(report.lunarAgeHoursRemainder, style)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LunarStatChip(
                                label = tr("عمر القمر", "Lunar Age"),
                                value = tr("$daysNum يوم و$hoursNum س", "${daysNum}d ${hoursNum}h"),
                                modifier = Modifier.weight(1f)
                            )
                            LunarStatChip(
                                label = tr("نسبة الإضاءة", "Illumination"),
                                value = "${SyrianCalendarEngine.formatDigits(report.illuminationPercent, style)}${tr("٪", "%")}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Visibility verdict card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("حالة الرؤية الفلكية", "Astronomical Visibility"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.visibilityStatus,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = report.visibilityDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Upcoming Lunar Milestones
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.NightsStay,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("أطوار القمر القادمة", "Upcoming Lunar Phases"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    report.upcomingEvents.forEach { ev ->
                        val monthStr = SyrianCalendarEngine.localizedSyriacMonth(ev.date.month, appLang)
                        val daysFrom = SyrianCalendarEngine.formatDigits(ev.daysFromSelected, style)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${SyrianCalendarEngine.formatDigits(ev.date.day, style)} $monthStr • ${SyrianCalendarEngine.formatDigits(ev.hijriDate.day, style)} ${ev.hijriDate.monthName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = tr("بعد $daysFrom يوم", "In $daysFrom days"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LargeMoonDiscCanvas(lunarAgeDays: Double) {
    Canvas(modifier = Modifier.size(132.dp)) {
        val radius = size.minDimension / 2f - 6f
        val center = Offset(size.width / 2f, size.height / 2f)
        val shadowColor = Color(0xFF233028)
        val litColor = Color(0xFFF6DF96)

        // Subtle halo
        drawCircle(
            color = litColor.copy(alpha = 0.14f),
            radius = radius + 6f,
            center = center
        )
        drawCircle(color = shadowColor, radius = radius, center = center)

        val synodic = 29.53058867
        val ratio = (lunarAgeDays / synodic).coerceIn(0.0, 1.0)
        val fullness = ((1.0 - cos(2.0 * PI * ratio)) / 2.0).toFloat()

        if (fullness > 0.03f) {
            val isWaxing = ratio <= 0.5
            drawArc(
                color = litColor,
                startAngle = if (isWaxing) -90f else 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f)
            )
            if (fullness > 0.5f) {
                val innerW = radius * 2f * ((fullness - 0.5f) * 2f)
                drawOval(
                    color = litColor,
                    topLeft = Offset(center.x - innerW / 2f, center.y - radius),
                    size = Size(innerW, radius * 2f)
                )
            } else {
                val maskW = radius * 2f * (1f - fullness * 2f)
                drawOval(
                    color = shadowColor,
                    topLeft = Offset(center.x - maskW / 2f, center.y - radius),
                    size = Size(maskW, radius * 2f)
                )
            }
        }
        drawCircle(
            color = Color(0xFFC59B38),
            radius = radius,
            center = center,
            style = Stroke(width = 2.5f)
        )
    }
}

@Composable
private fun LunarStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = Color(0x26FFFFFF),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD5D0C5),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE5C165),
                textAlign = TextAlign.Center
            )
        }
    }
}

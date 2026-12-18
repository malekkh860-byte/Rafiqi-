package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.calendar.SyrianGovernorate
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Traditional Damascene Ablaq stone-striped ornamental strip (الأبلق الدمشقي)
 * alternating emerald, warm ivory, gold, and terracotta crimson.
 */
@Composable
fun AblaqOrnamentStrip(
    modifier: Modifier = Modifier
) {
    val emerald = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val crimson = MaterialTheme.colorScheme.tertiary
    val cream = MaterialTheme.colorScheme.surfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val segmentCount = 16
        val segW = size.width / segmentCount
        val palette = listOf(emerald, cream, gold, crimson)
        for (i in 0 until segmentCount) {
            drawRect(
                color = palette[i % palette.size],
                topLeft = Offset(i * segW, 0f),
                size = Size(segW + 1f, size.height)
            )
        }
    }
}

/**
 * Damascene eight-pointed star divider (النجمة الدمشقية المثمنة).
 */
@Composable
fun DamasceneStarDivider(
    modifier: Modifier = Modifier
) {
    val gold = MaterialTheme.colorScheme.secondary
    val lineColor = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = lineColor,
            thickness = 1.dp
        )
        Canvas(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .size(20.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.44f
            // Two overlapping squares rotated 45 degrees form a classic Damascene 8-pointed star
            val sq1 = Path().apply {
                for (i in 0..3) {
                    val angle = (i * 90.0) * PI / 180.0
                    val x = cx + r * cos(angle).toFloat()
                    val y = cy + r * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            val sq2 = Path().apply {
                for (i in 0..3) {
                    val angle = (i * 90.0 + 45.0) * PI / 180.0
                    val x = cx + r * cos(angle).toFloat()
                    val y = cy + r * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(sq1, color = gold, style = Stroke(width = 2.2f))
            drawPath(sq2, color = gold, style = Stroke(width = 2.2f))
            drawCircle(color = gold, radius = 2.5f, center = Offset(cx, cy))
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = lineColor,
            thickness = 1.dp
        )
    }
}

/**
 * Custom Canvas lunar phase icon depicting the real illumination phase.
 */
@Composable
fun MoonPhaseIcon(
    lunarAgeDays: Double,
    modifier: Modifier = Modifier
) {
    val litColor = MaterialTheme.colorScheme.secondary
    val darkColor = MaterialTheme.colorScheme.surfaceVariant
    val rimColor = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier.size(26.dp)) {
        val radius = size.minDimension / 2f - 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = darkColor, radius = radius, center = center)

        val synodic = 29.53058867
        val ratio = (lunarAgeDays / synodic).coerceIn(0.0, 1.0)
        // Approximate visual sweep based on lunar age
        val fullness = ((1.0 - cos(2.0 * PI * ratio)) / 2.0).toFloat()
        if (fullness > 0.06f) {
            val isWaxing = ratio <= 0.5
            val startAngle = if (isWaxing) -90f else 90f
            drawArc(
                color = litColor,
                startAngle = startAngle,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f)
            )
            if (fullness > 0.5f) {
                val innerWidth = radius * 2f * ((fullness - 0.5f) * 2f)
                drawOval(
                    color = litColor,
                    topLeft = Offset(center.x - innerWidth / 2f, center.y - radius),
                    size = Size(innerWidth, radius * 2f)
                )
            } else {
                val maskWidth = radius * 2f * (1f - fullness * 2f)
                drawOval(
                    color = darkColor,
                    topLeft = Offset(center.x - maskWidth / 2f, center.y - radius),
                    size = Size(maskWidth, radius * 2f)
                )
            }
        }
        drawCircle(color = rimColor, radius = radius, center = center, style = Stroke(width = 1.5f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GovernoratePickerSheet(
    selectedGovernorate: SyrianGovernorate,
    onSelect: (SyrianGovernorate) -> Unit,
    onDismiss: () -> Unit
) {
    val appLang = LocalAppLanguage.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = tr("اختر مدينتك / محافظتك", "Select Your Governorate"),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    "لتحديد مواقيت الصلاة والطقس والقبلة بدقة (يمكن تغييرها لاحقاً من الإعدادات)",
                    "For accurate prayer times, weather & Qibla (changeable anytime in Settings)"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SyrianGovernorate.entries) { gov ->
                    val isSelected = gov == selectedGovernorate
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gov_item_${gov.name.lowercase()}")
                            .clickable {
                                onSelect(gov)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = gov.localizedName(appLang),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = tr("محددة", "Selected"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

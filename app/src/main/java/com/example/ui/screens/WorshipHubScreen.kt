package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.data.AppLanguage
import com.example.data.PrayerLogDoc
import com.example.data.PrayerStatus
import com.example.data.TrackedPrayer
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr
import com.example.worship.AdhkarCatalog
import com.example.worship.DhikrCategory

@Composable
fun WorshipHubScreen(
    numeralStyle: NumeralStyle,
    todayPrayerLog: PrayerLogDoc,
    recentPrayerLogs: List<PrayerLogDoc>,
    tasbeehTotal: Int,
    tasbeehSession: Int,
    tasbeehPresetIndex: Int,
    onSetPrayerStatus: (TrackedPrayer, PrayerStatus) -> Unit,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeehSession: () -> Unit,
    onSelectTasbeehPreset: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0=Prayers, 1=Tasbeeh, 2=Adhkar

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    SegmentedButton(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("worship_subtab_prayers")
                    ) {
                        Text(tr("عداد الصلوات", "Prayers"))
                    }
                    SegmentedButton(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("worship_subtab_tasbeeh")
                    ) {
                        Text(tr("المسبحة", "Tasbeeh"))
                    }
                    SegmentedButton(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("worship_subtab_adhkar")
                    ) {
                        Text(tr("الأذكار", "Adhkar"))
                    }
                }
            }
        }

        when (subTab) {
            0 -> PrayerTrackerView(
                numeralStyle = numeralStyle,
                todayLog = todayPrayerLog,
                recentLogs = recentPrayerLogs,
                onSetPrayerStatus = onSetPrayerStatus,
                modifier = Modifier.weight(1f)
            )
            1 -> TasbeehCounterView(
                numeralStyle = numeralStyle,
                totalCount = tasbeehTotal,
                sessionCount = tasbeehSession,
                presetIndex = tasbeehPresetIndex,
                onIncrement = onIncrementTasbeeh,
                onResetSession = onResetTasbeehSession,
                onSelectPreset = onSelectTasbeehPreset,
                modifier = Modifier.weight(1f)
            )
            else -> AdhkarLibraryView(
                numeralStyle = numeralStyle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrayerTrackerView(
    numeralStyle: NumeralStyle,
    todayLog: PrayerLogDoc,
    recentLogs: List<PrayerLogDoc>,
    onSetPrayerStatus: (TrackedPrayer, PrayerStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = TrackedPrayer.entries.count { todayLog.statusFor(it) != PrayerStatus.NONE }
    val masjidCount = TrackedPrayer.entries.count { todayLog.statusFor(it) == PrayerStatus.MASJID }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Mosque,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tr("عداد الصلوات اليومي", "Daily Prayer Tracker"),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(
                                    "من الضحى إلى العشاء • محفوظ في حسابك",
                                    "Duha through Isha • Cloud synced"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${SyrianCalendarEngine.formatDigits(completedCount, numeralStyle)}/${SyrianCalendarEngine.formatDigits(6, numeralStyle)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { completedCount / 6f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                if (masjidCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "ما شاء الله! أديت ${SyrianCalendarEngine.formatDigits(masjidCount, numeralStyle)} صلوات جماعة في المسجد اليوم",
                            "Great! $masjidCount prayers performed in Masjid today"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            TrackedPrayer.entries.forEach { prayer ->
                val currentStatus = todayLog.statusFor(prayer)
                LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prayerNameLocalized(prayer),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = statusContainerColor(currentStatus)
                        ) {
                            Text(
                                text = statusLabelLocalized(currentStatus),
                                style = MaterialTheme.typography.labelMedium,
                                color = statusContentColor(currentStatus),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrayerStatus.entries.forEach { status ->
                            val selected = currentStatus == status
                            FilterChip(
                                selected = selected,
                                onClick = { onSetPrayerStatus(prayer, status) },
                                label = {
                                    Text(
                                        text = statusShortLocalized(status),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = statusContainerColor(status),
                                    selectedLabelColor = statusContentColor(status)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("prayer_${prayer.id}_${status.code.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (recentLogs.isNotEmpty()) {
                LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = tr("سجل الأيام الأخيرة", "Recent Days Summary"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    recentLogs.take(7).forEach { log ->
                        val count = TrackedPrayer.entries.count { log.statusFor(it) != PrayerStatus.NONE }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = log.dateKey,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${SyrianCalendarEngine.formatDigits(count, numeralStyle)} / ${SyrianCalendarEngine.formatDigits(6, numeralStyle)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (count >= 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun TasbeehCounterView(
    numeralStyle: NumeralStyle,
    totalCount: Int,
    sessionCount: Int,
    presetIndex: Int,
    onIncrement: () -> Unit,
    onResetSession: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current
    val presets = AdhkarCatalog.tasbeehPresets
    val activePreset = presets.getOrElse(presetIndex) { presets.first() }
    val target = activePreset.targetCount.coerceAtLeast(1)
    val cycleProgress = ((sessionCount % target).takeIf { sessionCount == 0 || it != 0 } ?: target) / target.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = cycleProgress, label = "tasbeeh_ring")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEachIndexed { idx, preset ->
                    FilterChip(
                        selected = idx == presetIndex,
                        onClick = { onSelectPreset(idx) },
                        label = {
                            Text(
                                if (appLang == AppLanguage.ENGLISH) {
                                    preset.englishTransliteration.substringBefore(" (")
                                } else {
                                    preset.phrase
                                }
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tasbeeh_preset_$idx")
                    )
                }
            }

            LiquidGlassCard(contentPadding = PaddingValues(20.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = activePreset.phrase,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    if (appLang == AppLanguage.ENGLISH) {
                        Text(
                            text = activePreset.englishTransliteration,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = activePreset.localizedVirtue(appLang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val ringBg = MaterialTheme.colorScheme.surfaceVariant
                    val ringPrimary = MaterialTheme.colorScheme.primary
                    val ringGold = MaterialTheme.colorScheme.secondary

                    Box(
                        modifier = Modifier
                            .size(216.dp)
                            .clip(CircleShape)
                            .testTag("tasbeeh_tap_orb")
                            .clickable {
                                val nextSession = sessionCount + 1
                                if (nextSession % target == 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onIncrement()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 14.dp.toPx()
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        ringPrimary.copy(alpha = 0.22f),
                                        ringGold.copy(alpha = 0.08f)
                                    )
                                ),
                                radius = size.minDimension / 2f - strokeW
                            )
                            drawArc(
                                color = ringBg.copy(alpha = 0.55f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(ringPrimary, ringGold, ringPrimary)),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = SyrianCalendarEngine.formatDigits(sessionCount, numeralStyle),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${tr("الهدف", "Goal")}: ${SyrianCalendarEngine.formatDigits(target, numeralStyle)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = tr("اضغط للتسبيح", "Tap to count"),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "${tr("المجموع الكلي", "Lifetime Total")}: ${SyrianCalendarEngine.formatDigits(totalCount, numeralStyle)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        IconButton(
                            onClick = onResetSession,
                            modifier = Modifier.testTag("tasbeeh_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = tr("تصفير الجلسة", "Reset session"),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun AdhkarLibraryView(
    numeralStyle: NumeralStyle,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    var selectedCategory by rememberSaveable { mutableStateOf<DhikrCategory?>(null) }
    val itemProgress = remember { mutableStateMapOf<String, Int>() }

    val items = remember(selectedCategory) {
        if (selectedCategory == null) AdhkarCatalog.allAdhkar
        else AdhkarCatalog.allAdhkar.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(tr("الكل", "All")) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                DhikrCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.localizedTitle(appLang)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            items.forEach { item ->
                val count = itemProgress[item.id] ?: 0
                val done = count >= item.repeatTarget
                LiquidGlassCard(
                    contentPadding = PaddingValues(16.dp),
                    onClick = {
                        if (count < item.repeatTarget) {
                            itemProgress[item.id] = count + 1
                        } else {
                            itemProgress[item.id] = 0
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.localizedTitle(appLang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "${SyrianCalendarEngine.formatDigits(count, numeralStyle)}/${SyrianCalendarEngine.formatDigits(item.repeatTarget, numeralStyle)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (done) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.arabicText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (appLang == AppLanguage.ENGLISH && item.englishTranslation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.englishTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.localizedReference(appLang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.category.localizedTitle(appLang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun prayerNameLocalized(prayer: TrackedPrayer): String = when (prayer) {
    TrackedPrayer.DUHA -> tr("صلاة الضحى", "Duha")
    TrackedPrayer.FAJR -> tr("صلاة الفجر", "Fajr")
    TrackedPrayer.DHUHR -> tr("صلاة الظهر", "Dhuhr")
    TrackedPrayer.ASR -> tr("صلاة العصر", "Asr")
    TrackedPrayer.MAGHRIB -> tr("صلاة المغرب", "Maghrib")
    TrackedPrayer.ISHA -> tr("صلاة العشاء", "Isha")
}

@Composable
private fun statusLabelLocalized(status: PrayerStatus): String = when (status) {
    PrayerStatus.NONE -> tr("لم أصلِّ بعد", "Not Prayed")
    PrayerStatus.QADA -> tr("قضاء", "Qada")
    PrayerStatus.INDIVIDUAL -> tr("منفرد", "Individual")
    PrayerStatus.JAMAAT -> tr("جماعة", "Jamaat")
    PrayerStatus.MASJID -> tr("جماعة في المسجد", "In Masjid")
}

@Composable
private fun statusShortLocalized(status: PrayerStatus): String = when (status) {
    PrayerStatus.NONE -> tr("لم أصلِّ", "None")
    PrayerStatus.QADA -> tr("قضاء", "Qada")
    PrayerStatus.INDIVIDUAL -> tr("فرد", "Solo")
    PrayerStatus.JAMAAT -> tr("جماعة", "Group")
    PrayerStatus.MASJID -> tr("بالمسجد", "Masjid")
}

@Composable
private fun statusContainerColor(status: PrayerStatus): Color = when (status) {
    PrayerStatus.NONE -> MaterialTheme.colorScheme.surfaceVariant
    PrayerStatus.QADA -> MaterialTheme.colorScheme.tertiaryContainer
    PrayerStatus.INDIVIDUAL -> MaterialTheme.colorScheme.secondaryContainer
    PrayerStatus.JAMAAT -> MaterialTheme.colorScheme.primaryContainer
    PrayerStatus.MASJID -> MaterialTheme.colorScheme.primary
}

@Composable
private fun statusContentColor(status: PrayerStatus): Color = when (status) {
    PrayerStatus.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
    PrayerStatus.QADA -> MaterialTheme.colorScheme.onTertiaryContainer
    PrayerStatus.INDIVIDUAL -> MaterialTheme.colorScheme.onSecondaryContainer
    PrayerStatus.JAMAAT -> MaterialTheme.colorScheme.onPrimaryContainer
    PrayerStatus.MASJID -> MaterialTheme.colorScheme.onPrimary
}

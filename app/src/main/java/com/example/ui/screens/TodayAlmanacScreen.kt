package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.DayAlmanacInfo
import com.example.calendar.NumeralStyle
import com.example.calendar.OccasionCategory
import com.example.calendar.SyrianCalendarEngine
import com.example.calendar.SyrianGovernorate
import com.example.data.AppLanguage
import com.example.data.PrayerLogDoc
import com.example.data.PrayerStatus
import com.example.data.TrackedPrayer
import com.example.ui.OnThisDayLoadState
import com.example.ui.RafeeqiUiState
import com.example.ui.components.AblaqOrnamentStrip
import com.example.ui.components.DamasceneStarDivider
import com.example.ui.components.GovernoratePickerSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MoonPhaseIcon
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr

@Composable
fun TodayAlmanacScreen(
    uiState: RafeeqiUiState,
    onThisDayState: OnThisDayLoadState,
    weatherState: com.example.ui.WeatherLoadState,
    todayPrayerLog: PrayerLogDoc,
    userDisplayName: String,
    onRefreshFeed: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenWorshipTab: () -> Unit,
    onLockAppNow: () -> Unit,
    onStepDay: (Int) -> Unit,
    onGoToToday: () -> Unit,
    onSelectGovernorate: (SyrianGovernorate) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val context = LocalContext.current
    var showGovernorateSheet by remember { mutableStateOf(false) }
    val info = uiState.almanacInfo
    val numeralStyle = uiState.preferences.numeralStyle
    val isShowingToday = uiState.selectedDate == uiState.today

    if (showGovernorateSheet) {
        GovernoratePickerSheet(
            selectedGovernorate = uiState.preferences.governorate,
            onSelect = onSelectGovernorate,
            onDismiss = { showGovernorateSheet = false }
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isWide = maxWidth >= 720.dp
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 86.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DamascusHeroHeader(
                governorate = uiState.preferences.governorate,
                userDisplayName = userDisplayName,
                pinEnabled = uiState.preferences.pinLockEnabled,
                onOpenGovernorates = { showGovernorateSheet = true },
                onLockNow = onLockAppNow,
                onShareDay = {
                    val shareText = buildShareText(info, uiState.preferences.governorate, numeralStyle, appLang)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    context.startActivity(
                        Intent.createChooser(
                            sendIntent,
                            localize(appLang, "مشاركة ورقة الرزنامة", "Share Almanac Sheet")
                        )
                    )
                }
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedVisibility(visible = !isShowingToday) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AssistChip(
                            onClick = onGoToToday,
                            label = { Text(tr("العودة لليوم", "Back to Today")) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Today,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("back_to_today_button")
                        )
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (isShowingToday) 16.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TearOffAlmanacCard(
                                info = info,
                                numeralStyle = numeralStyle,
                                onStepDay = onStepDay,
                                modifier = Modifier.fillMaxWidth()
                            )
                            PrayerSummaryCard(
                                todayLog = todayPrayerLog,
                                numeralStyle = numeralStyle,
                                onOpenWorship = onOpenWorshipTab
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.95f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (info.occasions.isNotEmpty()) {
                                OccasionsCard(info = info)
                            }
                            PrayerTimesCard(
                                info = info,
                                governorate = uiState.preferences.governorate,
                                numeralStyle = numeralStyle,
                                isToday = isShowingToday
                            )
                            HomeWeatherSummaryCard(
                                weatherState = weatherState,
                                governorate = uiState.preferences.governorate,
                                numeralStyle = numeralStyle,
                                onRefresh = onRefreshWeather,
                                onOpenFullForecast = onOpenWeather
                            )
                            OnThisDayLiveCard(
                                state = onThisDayState,
                                numeralStyle = numeralStyle,
                                onRefresh = onRefreshFeed
                            )
                            DailyWisdomCard(info = info)
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(if (isShowingToday) 6.dp else 0.dp))
                    TearOffAlmanacCard(
                        info = info,
                        numeralStyle = numeralStyle,
                        onStepDay = onStepDay,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (info.occasions.isNotEmpty()) {
                        OccasionsCard(info = info)
                    }
                    HomeWeatherSummaryCard(
                        weatherState = weatherState,
                        governorate = uiState.preferences.governorate,
                        numeralStyle = numeralStyle,
                        onRefresh = onRefreshWeather,
                        onOpenFullForecast = onOpenWeather
                    )
                    PrayerSummaryCard(
                        todayLog = todayPrayerLog,
                        numeralStyle = numeralStyle,
                        onOpenWorship = onOpenWorshipTab
                    )
                    PrayerTimesCard(
                        info = info,
                        governorate = uiState.preferences.governorate,
                        numeralStyle = numeralStyle,
                        isToday = isShowingToday
                    )
                    OnThisDayLiveCard(
                        state = onThisDayState,
                        numeralStyle = numeralStyle,
                        onRefresh = onRefreshFeed
                    )
                    DailyWisdomCard(info = info)
                }
            }
        }
    }
}

@Composable
private fun DamascusHeroHeader(
    governorate: SyrianGovernorate,
    userDisplayName: String,
    pinEnabled: Boolean,
    onOpenGovernorates: () -> Unit,
    onLockNow: () -> Unit,
    onShareDay: () -> Unit
) {
    val appLang = LocalAppLanguage.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_damascus_banner_1797605373877),
            contentDescription = tr(
                "لوحة تراثية لمدينة دمشق القديمة وقاسيون والياسمين الشامي",
                "Traditional artwork of Old Damascus, Mount Qasioun, and jasmine"
            ),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x880E2F1E),
                            Color(0xD90E2419)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("رفيقي", "Rafeeqi"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFFBF7EE)
                )
                Text(
                    text = if (userDisplayName.isNotBlank()) {
                        "${tr("مرحباً", "Welcome")} $userDisplayName"
                    } else {
                        tr("الرفيق الشامي للتقويم والقرآن والأدوات", "Syrian Companion for Calendar, Quran & Tools")
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFE5C165)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0x38FFFFFF),
                    border = BorderStroke(1.dp, Color(0x66E5C165)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("governorate_chip")
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenGovernorates)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = tr("اختيار المحافظة", "Select Governorate"),
                            tint = Color(0xFFE5C165),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = governorate.localizedName(appLang),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFBF7EE)
                        )
                    }
                }
                if (pinEnabled) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0x38FFFFFF),
                        border = BorderStroke(1.dp, Color(0x4DFFFFFF))
                    ) {
                        IconButton(
                            onClick = onLockNow,
                            modifier = Modifier.testTag("quick_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = tr("قفل البرنامج الآن", "Lock app now"),
                                tint = Color(0xFFE5C165)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0x38FFFFFF),
                    border = BorderStroke(1.dp, Color(0x4DFFFFFF))
                ) {
                    IconButton(
                        onClick = onShareDay,
                        modifier = Modifier.testTag("share_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = tr("مشاركة ورقة اليوم", "Share Today Sheet"),
                            tint = Color(0xFFFBF7EE)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TearOffAlmanacCard(
    info: DayAlmanacInfo,
    numeralStyle: NumeralStyle,
    onStepDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRedDay = info.isFriday || info.isOfficialHoliday
    val accentColor = if (isRedDay) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    LiquidGlassCard(
        modifier = modifier.pointerInput(info.gregorian) {
            detectHorizontalDragGestures(
                onDragStart = { dragAccumulated = 0f },
                onHorizontalDrag = { _, dragAmount -> dragAccumulated += dragAmount },
                onDragEnd = {
                    if (dragAccumulated > 80f) {
                        onStepDay(1)
                    } else if (dragAccumulated < -80f) {
                        onStepDay(-1)
                    }
                }
            )
        }
    ) {
        AblaqOrnamentStrip()

        AnimatedContent(
            targetState = info,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "almanac_day_sheet"
        ) { day ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onStepDay(-1) },
                        modifier = Modifier.testTag("prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                            contentDescription = tr("اليوم السابق", "Previous Day"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isRedDay) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = day.dayOfWeekName,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isRedDay) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { onStepDay(1) },
                        modifier = Modifier.testTag("next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = tr("اليوم التالي", "Next Day"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = SyrianCalendarEngine.formatDigits(day.gregorian.day, numeralStyle),
                    style = MaterialTheme.typography.displayLarge,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${day.syriacMonthName} ${SyrianCalendarEngine.formatDigits(day.gregorian.year, numeralStyle)} ${tr("م", "AD")}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))
                DamasceneStarDivider()
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr("التاريخ الهجري", "Hijri Date"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${SyrianCalendarEngine.formatDigits(day.hijri.day, numeralStyle)} ${day.hijri.monthName} ${SyrianCalendarEngine.formatDigits(day.hijri.year, numeralStyle)} ${tr("هـ", "AH")}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WbSunny,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tr("الموسم الشعبي", "Season"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = day.syriacSeasonName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoonPhaseIcon(lunarAgeDays = day.moonPhase.lunarAgeDays)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tr("طور القمر", "Moon"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${day.moonPhase.name} (${SyrianCalendarEngine.formatDigits(day.moonPhase.illuminationPercent, numeralStyle)}${tr("٪", "%")})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = day.syriacSeasonNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PrayerSummaryCard(
    todayLog: PrayerLogDoc,
    numeralStyle: NumeralStyle,
    onOpenWorship: () -> Unit
) {
    val completed = TrackedPrayer.entries.count { todayLog.statusFor(it) != PrayerStatus.NONE }
    LiquidGlassCard(
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenWorship
    ) {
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
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("عداد الصلوات (الضحى – العشاء)", "Prayer Tracker (Duha – Isha)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "${SyrianCalendarEngine.formatDigits(completed, numeralStyle)}/${SyrianCalendarEngine.formatDigits(6, numeralStyle)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TrackedPrayer.entries.forEach { prayer ->
                val st = todayLog.statusFor(prayer)
                val done = st != PrayerStatus.NONE
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when (prayer) {
                                TrackedPrayer.DUHA -> tr("الضحى", "Duha")
                                TrackedPrayer.FAJR -> tr("الفجر", "Fajr")
                                TrackedPrayer.DHUHR -> tr("الظهر", "Dhuhr")
                                TrackedPrayer.ASR -> tr("العصر", "Asr")
                                TrackedPrayer.MAGHRIB -> tr("المغرب", "Maghrib")
                                TrackedPrayer.ISHA -> tr("العشاء", "Isha")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                            color = if (done) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = when (st) {
                                PrayerStatus.NONE -> tr("لم أصلِّ", "None")
                                PrayerStatus.QADA -> tr("قضاء", "Qada")
                                PrayerStatus.INDIVIDUAL -> tr("فرد", "Solo")
                                PrayerStatus.JAMAAT -> tr("جماعة", "Group")
                                PrayerStatus.MASJID -> tr("بالمسجد", "Masjid")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnThisDayLiveCard(
    state: OnThisDayLoadState,
    numeralStyle: NumeralStyle,
    onRefresh: () -> Unit
) {
    LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.HistoryEdu,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("أحدث حدث في مثل هذا اليوم", "On This Day (Live Feed)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_on_this_day_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = tr("تحديث من الإنترنت", "Refresh from Internet"),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (state) {
            OnThisDayLoadState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        text = tr("جاري جلب أحداث اليوم من الإنترنت...", "Fetching today's events..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is OnThisDayLoadState.Error -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    TextButton(onClick = onRefresh) {
                        Text(tr("إعادة المحاولة", "Retry"))
                    }
                }
            }
            is OnThisDayLoadState.Success -> {
                val topEvents = state.events.take(4)
                if (topEvents.isEmpty()) {
                    Text(
                        text = tr("لا توجد أحداث مسجلة لهذا التاريخ.", "No events recorded for this date."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topEvents.forEachIndexed { idx, event ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = SyrianCalendarEngine.formatDigits(event.year, numeralStyle),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OccasionsCard(info: DayAlmanacInfo) {
    LiquidGlassCard(
        tintColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("مناسبة اليوم", "Today's Occasions"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            info.occasions.forEach { occasion ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${occasion.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    if (occasion.isOfficialHoliday) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiary
                        ) {
                            Text(
                                text = tr("عطلة رسمية", "Official"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else if (occasion.category == OccasionCategory.RELIGIOUS) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = tr("مناسبة دينية", "Islamic"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesCard(
    info: DayAlmanacInfo,
    governorate: SyrianGovernorate,
    numeralStyle: NumeralStyle,
    isToday: Boolean
) {
    LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val appLang = LocalAppLanguage.current
                Text(
                    text = "${tr("مواقيت الصلاة", "Prayer Times")} — ${governorate.localizedName(appLang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val firstRow = info.prayerTimes.slots.take(3)
        val secondRow = info.prayerTimes.slots.drop(3)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                firstRow.forEach { slot ->
                    val isNext = isToday && slot.id == info.prayerTimes.nextPrayerId
                    PrayerSlotTile(
                        name = slot.arabicName,
                        time = SyrianCalendarEngine.formatDigits(slot.formattedTime, numeralStyle),
                        isHighlighted = isNext,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                secondRow.forEach { slot ->
                    val isNext = isToday && slot.id == info.prayerTimes.nextPrayerId
                    PrayerSlotTile(
                        name = slot.arabicName,
                        time = SyrianCalendarEngine.formatDigits(slot.formattedTime, numeralStyle),
                        isHighlighted = isNext,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerSlotTile(
    name: String,
    time: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isHighlighted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val borderColor = if (isHighlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(bgColor)
            .border(
                width = if (isHighlighted) 1.5.dp else 0.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.small
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = time,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isHighlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DailyWisdomCard(info: DayAlmanacInfo) {
    LiquidGlassCard(
        tintColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.FormatQuote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tr("حكمة ومثل شامي", "Syrian Proverb"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "«${info.proverb.text}»",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "— ${info.proverb.attribution}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
    }
}

private fun buildShareText(
    info: DayAlmanacInfo,
    governorate: SyrianGovernorate,
    numeralStyle: NumeralStyle,
    language: AppLanguage
): String {
    val gDay = SyrianCalendarEngine.formatDigits(info.gregorian.day, numeralStyle)
    val gYear = SyrianCalendarEngine.formatDigits(info.gregorian.year, numeralStyle)
    val hDay = SyrianCalendarEngine.formatDigits(info.hijri.day, numeralStyle)
    val hYear = SyrianCalendarEngine.formatDigits(info.hijri.year, numeralStyle)
    val prayers = info.prayerTimes.slots.joinToString(" | ") {
        "${it.arabicName}: ${SyrianCalendarEngine.formatDigits(it.formattedTime, numeralStyle)}"
    }
    val isEn = language == AppLanguage.ENGLISH
    val occasionLine = if (info.occasions.isNotEmpty()) {
        if (isEn) "\nOccasions: ${info.occasions.joinToString(", ") { it.title }}"
        else "\nمناسبة اليوم: ${info.occasions.joinToString("، ") { it.title }}"
    } else ""

    return buildString {
        if (isEn) {
            appendLine("📅 Rafeeqi Syrian Almanac — ${info.dayOfWeekName}")
            appendLine("• Gregorian: $gDay ${info.syriacMonthName} $gYear AD")
            appendLine("• Hijri: $hDay ${info.hijri.monthName} $hYear AH")
            appendLine("• Season: ${info.syriacSeasonName} | Moon: ${info.moonPhase.name}$occasionLine")
            appendLine("🕌 Prayer Times (${governorate.englishName}): $prayers")
            append("✨ “${info.proverb.text}”")
        } else {
            appendLine("📅 رزنامة رفيقي السورية — ${info.dayOfWeekName}")
            appendLine("• الميلادي: $gDay ${info.syriacMonthName} $gYear م")
            appendLine("• الهجري: $hDay ${info.hijri.monthName} $hYear هـ")
            appendLine("• الموسم: ${info.syriacSeasonName} | القمر: ${info.moonPhase.name}$occasionLine")
            appendLine("🕌 مواقيت ${governorate.arabicName}: $prayers")
            append("✨ «${info.proverb.text}»")
        }
    }
}

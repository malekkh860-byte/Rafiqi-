package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.GregorianDate
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.calendar.SyrianGovernorate
import com.example.calendar.WeekStartDay
import com.example.data.AppLanguage
import com.example.ui.ConverterDirection
import com.example.ui.HomeFenceTelemetry
import com.example.ui.RafeeqiUiState
import com.example.ui.components.DamasceneStarDivider
import com.example.ui.components.GovernoratePickerSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun ToolsAndSettingsScreen(
    uiState: RafeeqiUiState,
    homeTelemetry: HomeFenceTelemetry,
    accountUid: String,
    accountEmail: String,
    userDisplayName: String,
    userFriendCode: String,
    onSaveHomeLocation: () -> Boolean,
    onToggleHomeAlerts: (Boolean) -> Unit,
    onCheckHomeNow: () -> Unit,
    onClearHomeLocation: () -> Unit,
    onEnablePinLock: (String) -> Unit,
    onDisablePinLock: () -> Unit,
    onSignOut: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetConverterDirection: (ConverterDirection) -> Unit,
    onStepGregorianConverter: (Int, Int, Int) -> Unit,
    onSetGregorianMonth: (Int) -> Unit,
    onStepHijriConverter: (Int, Int, Int) -> Unit,
    onSetHijriMonth: (Int) -> Unit,
    onOpenDateInAlmanac: (GregorianDate) -> Unit,
    onSelectGovernorate: (SyrianGovernorate) -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onSetWeekStartDay: (WeekStartDay) -> Unit,
    onSetNumeralStyle: (NumeralStyle) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var showGovernorateSheet by remember { mutableStateOf(false) }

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
        val isWide = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DateConverterCard(
                                uiState = uiState,
                                onSetDirection = onSetConverterDirection,
                                onStepGregorian = onStepGregorianConverter,
                                onSetGregorianMonth = onSetGregorianMonth,
                                onStepHijri = onStepHijriConverter,
                                onSetHijriMonth = onSetHijriMonth,
                                onOpenDateInAlmanac = onOpenDateInAlmanac,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeLocationAdhkarCard(
                                homeSaved = uiState.preferences.homeSaved,
                                alertsEnabled = uiState.preferences.homeAlertsEnabled,
                                homeLat = uiState.preferences.homeLatitude,
                                homeLng = uiState.preferences.homeLongitude,
                                telemetry = homeTelemetry,
                                onSaveHome = onSaveHomeLocation,
                                onToggleAlerts = onToggleHomeAlerts,
                                onCheckNow = onCheckHomeNow,
                                onClearHome = onClearHomeLocation
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SettingsCard(
                                uiState = uiState,
                                onSetLanguage = onSetLanguage,
                                onOpenGovernorates = { showGovernorateSheet = true },
                                onSetHijriOffset = onSetHijriOffset,
                                onSetWeekStartDay = onSetWeekStartDay,
                                onSetNumeralStyle = onSetNumeralStyle,
                                onSetThemeMode = onSetThemeMode,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AppLockAndAccountCard(
                                pinEnabled = uiState.preferences.pinLockEnabled,
                                userDisplayName = userDisplayName,
                                userFriendCode = userFriendCode,
                                onEnablePin = onEnablePinLock,
                                onDisablePin = onDisablePinLock,
                                onSignOut = onSignOut
                            )
                        }
                    }
                } else {
                    SettingsCard(
                        uiState = uiState,
                        onSetLanguage = onSetLanguage,
                        onOpenGovernorates = { showGovernorateSheet = true },
                        onSetHijriOffset = onSetHijriOffset,
                        onSetWeekStartDay = onSetWeekStartDay,
                        onSetNumeralStyle = onSetNumeralStyle,
                        onSetThemeMode = onSetThemeMode,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HomeLocationAdhkarCard(
                        homeSaved = uiState.preferences.homeSaved,
                        alertsEnabled = uiState.preferences.homeAlertsEnabled,
                        homeLat = uiState.preferences.homeLatitude,
                        homeLng = uiState.preferences.homeLongitude,
                        telemetry = homeTelemetry,
                        onSaveHome = onSaveHomeLocation,
                        onToggleAlerts = onToggleHomeAlerts,
                        onCheckNow = onCheckHomeNow,
                        onClearHome = onClearHomeLocation
                    )
                    AppLockAndAccountCard(
                        pinEnabled = uiState.preferences.pinLockEnabled,
                        userDisplayName = userDisplayName,
                        userFriendCode = userFriendCode,
                        onEnablePin = onEnablePinLock,
                        onDisablePin = onDisablePinLock,
                        onSignOut = onSignOut
                    )
                    DateConverterCard(
                        uiState = uiState,
                        onSetDirection = onSetConverterDirection,
                        onStepGregorian = onStepGregorianConverter,
                        onSetGregorianMonth = onSetGregorianMonth,
                        onStepHijri = onStepHijriConverter,
                        onSetHijriMonth = onSetHijriMonth,
                        onOpenDateInAlmanac = onOpenDateInAlmanac,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DeveloperKeyVaultCard(
                    accountUid = accountUid,
                    accountEmail = accountEmail
                )

                DeveloperCreditCard()
            }
        }
    }
}

@Composable
private fun HomeLocationAdhkarCard(
    homeSaved: Boolean,
    alertsEnabled: Boolean,
    homeLat: Double,
    homeLng: Double,
    telemetry: HomeFenceTelemetry,
    onSaveHome: () -> Boolean,
    onToggleAlerts: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onClearHome: () -> Unit
) {
    val appLang = LocalAppLanguage.current
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val locOk = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locOk) {
            onSaveHome()
        }
    }

    LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("حارس أذكار المنزل", "Home Adhkar Guard"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (homeSaved) {
                Switch(
                    checked = alertsEnabled,
                    onCheckedChange = onToggleAlerts,
                    modifier = Modifier.testTag("home_alerts_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = telemetry.localizedStatus(appLang),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (homeSaved) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format(Locale.US, "%.4f, %.4f", homeLat, homeLng),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val perms = buildList {
                        add(Manifest.permission.ACCESS_FINE_LOCATION)
                        add(Manifest.permission.ACCESS_COARSE_LOCATION)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }.toTypedArray()
                    if (!onSaveHome()) {
                        permLauncher.launch(perms)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("save_home_location_button")
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (homeSaved) tr("تحديث موقع المنزل", "Update Home") else tr("حفظ موقعي كمنزل", "Set Home Here")
                )
            }
            if (homeSaved) {
                OutlinedButton(
                    onClick = onCheckNow,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("فحص الآن", "Check"))
                }
                OutlinedButton(
                    onClick = onClearHome,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("حذف", "Clear"))
                }
            }
        }
    }
}

@Composable
private fun AppLockAndAccountCard(
    pinEnabled: Boolean,
    userDisplayName: String,
    userFriendCode: String,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onSignOut: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinMsg by remember { mutableStateOf<String?>(null) }
    val appLang = LocalAppLanguage.current

    LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("قفل البرنامج برمز مرور", "App PIN Lock"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (pinEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("قفل البرنامج مفعّل (٤ أرقام)", "PIN Lock is active (4 digits)"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = onDisablePin,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("disable_pin_button")
                    ) {
                        Text(tr("إلغاء القفل", "Disable"))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinInput = it },
                        label = { Text(tr("رمز من ٤ أرقام", "4-digit PIN")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_setup_input")
                    )
                    Button(
                        onClick = {
                            if (pinInput.length == 4) {
                                onEnablePin(pinInput)
                                pinInput = ""
                                pinMsg = null
                            } else {
                                pinMsg = localize(appLang, "أدخل ٤ أرقام", "Enter 4 digits")
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("enable_pin_button")
                    ) {
                        Text(tr("تفعيل", "Enable"))
                    }
                }
                if (pinMsg != null) {
                    Text(
                        text = pinMsg.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            DamasceneStarDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = userDisplayName.ifBlank { tr("حساب جوجل", "Google Account") },
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (userFriendCode.isNotBlank()) {
                            Text(
                                text = "${tr("رمز الصداقة", "Friend Code")}: $userFriendCode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("خروج", "Sign Out"))
                }
            }
        }
    }
}

@Composable
private fun DeveloperCreditCard() {
    LiquidGlassCard(
        tintColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DamasceneStarDivider()
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tr("صناعة بواسطة مالك خلوف", "Made by Malek Khallouf"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = tr("رفيقي — النسخة الدمشقية الزجاجية", "Rafeeqi — Damascene Liquid Glass Edition"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DateConverterCard(
    uiState: RafeeqiUiState,
    onSetDirection: (ConverterDirection) -> Unit,
    onStepGregorian: (Int, Int, Int) -> Unit,
    onSetGregorianMonth: (Int) -> Unit,
    onStepHijri: (Int, Int, Int) -> Unit,
    onSetHijriMonth: (Int) -> Unit,
    onOpenDateInAlmanac: (GregorianDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val conv = uiState.converterState
    val style = uiState.preferences.numeralStyle
    val offsetDays = uiState.preferences.hijriOffsetDays

    val targetGregorianDate = if (conv.direction == ConverterDirection.GREGORIAN_TO_HIJRI) {
        GregorianDate(conv.gYear, conv.gMonth, conv.gDay)
    } else {
        SyrianCalendarEngine.hijriToGregorian(conv.hYear, conv.hMonth, conv.hDay, offsetDays)
    }
    val convertedHijri = SyrianCalendarEngine.gregorianToHijri(targetGregorianDate, offsetDays, appLang)
    val dayOfWeek = SyrianCalendarEngine.getDayAlmanac(
        date = targetGregorianDate,
        governorate = uiState.preferences.governorate,
        hijriOffsetDays = offsetDays,
        includeCurrentPrayerHighlight = false,
        language = appLang
    )

    val gregorianMonthsList = if (appLang == AppLanguage.ENGLISH) {
        SyrianCalendarEngine.syriacMonthsEn
    } else {
        SyrianCalendarEngine.syriacMonths
    }
    val hijriMonthsList = if (appLang == AppLanguage.ENGLISH) {
        SyrianCalendarEngine.hijriMonthsEn
    } else {
        SyrianCalendarEngine.hijriMonths
    }

    LiquidGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("محول التاريخ", "Date Converter"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("converter_direction_toggle")
            ) {
                SegmentedButton(
                    selected = conv.direction == ConverterDirection.GREGORIAN_TO_HIJRI,
                    onClick = { onSetDirection(ConverterDirection.GREGORIAN_TO_HIJRI) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text(tr("ميلادي ← هجري", "Greg → Hijri"))
                }
                SegmentedButton(
                    selected = conv.direction == ConverterDirection.HIJRI_TO_GREGORIAN,
                    onClick = { onSetDirection(ConverterDirection.HIJRI_TO_GREGORIAN) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text(tr("هجري ← ميلادي", "Hijri → Greg"))
                }
            }

            if (conv.direction == ConverterDirection.GREGORIAN_TO_HIJRI) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepperBox(
                        label = tr("اليوم", "Day"),
                        valueText = SyrianCalendarEngine.formatDigits(conv.gDay, style),
                        onDecrement = { onStepGregorian(0, 0, -1) },
                        onIncrement = { onStepGregorian(0, 0, 1) },
                        modifier = Modifier.weight(1f)
                    )
                    StepperBox(
                        label = tr("السنة", "Year"),
                        valueText = SyrianCalendarEngine.formatDigits(conv.gYear, style),
                        onDecrement = { onStepGregorian(-1, 0, 0) },
                        onIncrement = { onStepGregorian(1, 0, 0) },
                        modifier = Modifier.weight(1f)
                    )
                }
                MonthDropdownSelector(
                    selectedMonthIndex = conv.gMonth,
                    months = gregorianMonthsList,
                    onSelectMonth = onSetGregorianMonth
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepperBox(
                        label = tr("اليوم", "Day"),
                        valueText = SyrianCalendarEngine.formatDigits(conv.hDay, style),
                        onDecrement = { onStepHijri(0, 0, -1) },
                        onIncrement = { onStepHijri(0, 0, 1) },
                        modifier = Modifier.weight(1f)
                    )
                    StepperBox(
                        label = tr("السنة", "Year"),
                        valueText = SyrianCalendarEngine.formatDigits(conv.hYear, style),
                        onDecrement = { onStepHijri(-1, 0, 0) },
                        onIncrement = { onStepHijri(1, 0, 0) },
                        modifier = Modifier.weight(1f)
                    )
                }
                MonthDropdownSelector(
                    selectedMonthIndex = conv.hMonth,
                    months = hijriMonthsList,
                    onSelectMonth = onSetHijriMonth
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = tr("النتيجة الموافقة", "Converted Result"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (conv.direction == ConverterDirection.GREGORIAN_TO_HIJRI) {
                            "${dayOfWeek.dayOfWeekName}, ${SyrianCalendarEngine.formatDigits(convertedHijri.day, style)} ${convertedHijri.monthName} ${SyrianCalendarEngine.formatDigits(convertedHijri.year, style)} ${tr("هـ", "AH")}"
                        } else {
                            val monthText = SyrianCalendarEngine.localizedSyriacMonth(targetGregorianDate.month, appLang)
                            "${dayOfWeek.dayOfWeekName}, ${SyrianCalendarEngine.formatDigits(targetGregorianDate.day, style)} $monthText ${SyrianCalendarEngine.formatDigits(targetGregorianDate.year, style)} ${tr("م", "AD")}"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${dayOfWeek.syriacSeasonName} • ${tr("القمر", "Moon")}: ${dayOfWeek.moonPhase.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Button(
                onClick = { onOpenDateInAlmanac(targetGregorianDate) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_converted_day_button")
            ) {
                Text(tr("فتح في ورقة اليوم", "Open in Almanac"))
            }
        }
    }
}

@Composable
private fun StepperBox(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(Icons.Filled.Remove, contentDescription = "${tr("إنقاص", "Decrease")} $label")
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Filled.Add, contentDescription = "${tr("زيادة", "Increase")} $label")
                }
            }
        }
    }
}

@Composable
private fun MonthDropdownSelector(
    selectedMonthIndex: Int,
    months: List<String>,
    onSelectMonth: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tr("الشهر", "Month")}: ${months[(selectedMonthIndex - 1).coerceIn(0, 11)]}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = tr("الشهر", "Month"))
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            months.forEachIndexed { idx, name ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelectMonth(idx + 1)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    uiState: RafeeqiUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onOpenGovernorates: () -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onSetWeekStartDay: (WeekStartDay) -> Unit,
    onSetNumeralStyle: (NumeralStyle) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val prefs = uiState.preferences
    val style = prefs.numeralStyle

    LiquidGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("الإعدادات والتخصيص", "Settings & Preferences"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("لغة التطبيق", "App Language"),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = prefs.language == lang,
                            onClick = { onSetLanguage(lang) },
                            label = { Text(lang.displayName) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_governorate_row")
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onOpenGovernorates)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tr("المحافظة السورية", "Syrian Governorate"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = prefs.governorate.localizedName(appLang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = tr("تغيير", "Change"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("تعديل الهلال الهجري", "Hijri Crescent Offset"),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (-2..2).forEach { offset ->
                        val label = when {
                            offset > 0 -> "+${SyrianCalendarEngine.formatDigits(offset, style)}"
                            else -> SyrianCalendarEngine.formatDigits(offset, style)
                        }
                        FilterChip(
                            selected = prefs.hijriOffsetDays == offset,
                            onClick = { onSetHijriOffset(offset) },
                            label = { Text(label) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("بداية الأسبوع", "Week Start Day"),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeekStartDay.entries.forEach { day ->
                        FilterChip(
                            selected = prefs.weekStartDay == day,
                            onClick = { onSetWeekStartDay(day) },
                            label = { Text(day.localizedName(appLang)) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("شكل الأرقام", "Numeral Style"),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = prefs.numeralStyle == NumeralStyle.EASTERN_ARABIC,
                        onClick = { onSetNumeralStyle(NumeralStyle.EASTERN_ARABIC) },
                        label = { Text(tr("مشرقية (١٢٣)", "Eastern (١٢٣)")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = prefs.numeralStyle == NumeralStyle.WESTERN_ARABIC,
                        onClick = { onSetNumeralStyle(NumeralStyle.WESTERN_ARABIC) },
                        label = { Text(tr("قياسية (123)", "Western (123)")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("المظهر", "Theme"),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = listOf(
                        AppThemeMode.SYSTEM to tr("النظام", "System"),
                        AppThemeMode.LIGHT to tr("نهار", "Light"),
                        AppThemeMode.DARK to tr("ليلي", "Dark")
                    )
                    modes.forEach { (mode, title) ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tr(
                            "المواقيت والأذكار مبنية على حسابات فلكية دقيقة لجميع المحافظات السورية.",
                            "Prayer times and almanac calculations are astronomically tailored for all 14 Syrian governorates."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

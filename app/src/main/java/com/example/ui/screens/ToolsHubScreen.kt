package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.GregorianDate
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianGovernorate
import com.example.calendar.WeekStartDay
import com.example.data.AppLanguage
import com.example.tools.CompassReading
import com.example.tools.LightReading
import com.example.tools.MetalReading
import com.example.tools.MorseTransmissionState
import com.example.ui.ConverterDirection
import com.example.ui.HomeFenceTelemetry
import com.example.ui.RafeeqiUiState
import com.example.ui.components.AblaqOrnamentStrip
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr

private enum class ActiveTool {
    HUB,
    COMPASS,
    MORSE,
    METAL,
    LIGHT,
    WEATHER,
    CONVERTER_SETTINGS
}

private data class ToolTileSpec(
    val tool: ActiveTool,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val icon: ImageVector,
    val testTag: String
)

private val toolTiles = listOf(
    ToolTileSpec(ActiveTool.COMPASS, "البوصلة والقبلة", "Compass & Qibla", "تحديد الشمال واتجاه القبلة بالحساسات أو الشمس", "Sensors or solar azimuth Qibla finder", Icons.Outlined.Explore, "tool_card_compass"),
    ToolTileSpec(ActiveTool.MORSE, "شفرة مورس بالمصباح", "Morse Flashlight", "إرسال الرسائل الضوئية بالـ LED والشاشة", "LED torch, screen beacon & tone Morse", Icons.Outlined.FlashlightOn, "tool_card_morse"),
    ToolTileSpec(ActiveTool.METAL, "حساس المعادن", "Metal Detector", "قياس المجال المغناطيسي بالميكروتسلا", "Magnetic field meter in µT", Icons.Outlined.Sensors, "tool_card_metal"),
    ToolTileSpec(ActiveTool.LIGHT, "حساس الإضاءة", "Light Meter", "قياس شدة الضوء بوحدة اللوكس (Lux)", "Ambient light sensor in Lux", Icons.Outlined.LightMode, "tool_card_light"),
    ToolTileSpec(ActiveTool.WEATHER, "الطقس ١٦ يوماً", "16-Day Weather", "توقعات الطقس لأطول مدة حسب المدينة", "Extended city weather forecast", Icons.Outlined.WbSunny, "tool_card_weather"),
    ToolTileSpec(ActiveTool.CONVERTER_SETTINGS, "الإعدادات والمحول", "Settings & Guard", "اللغة، حارس المنزل، القفل، ومحول التاريخ", "Language, Home Guard, PIN & Converter", Icons.Outlined.SwapHoriz, "tool_card_converter")
)

@Composable
fun ToolsHubScreen(
    uiState: RafeeqiUiState,
    weatherState: com.example.ui.WeatherLoadState,
    homeTelemetry: HomeFenceTelemetry,
    userDisplayName: String,
    userFriendCode: String,
    accountUid: String,
    accountEmail: String,
    compassReading: CompassReading,
    metalReading: MetalReading,
    lightReading: LightReading,
    morseState: MorseTransmissionState,
    onRefreshWeather: () -> Unit,
    onSetCompassActive: (Boolean) -> Unit,
    onSetMetalActive: (Boolean) -> Unit,
    onCalibrateMetal: () -> Unit,
    onSetLightActive: (Boolean) -> Unit,
    onRefreshLocation: () -> Boolean,
    onClearCustomLocation: () -> Unit,
    onEncodeMorsePreview: (String) -> String,
    onStartMorse: (String, Int, Boolean, Boolean) -> Unit,
    onStopMorse: () -> Unit,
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
    var activeTool by rememberSaveable { mutableStateOf(ActiveTool.HUB) }

    if (activeTool != ActiveTool.HUB) {
        BackHandler { activeTool = ActiveTool.HUB }
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    AblaqOrnamentStrip()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { activeTool = ActiveTool.HUB },
                            modifier = Modifier.testTag("tool_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("رجوع للأدوات", "Back to tools"))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        val title = when (activeTool) {
                            ActiveTool.COMPASS -> tr("البوصلة والقبلة", "Compass & Qibla")
                            ActiveTool.MORSE -> tr("شفرة مورس بالمصباح", "Morse Flashlight")
                            ActiveTool.METAL -> tr("حساس المعادن", "Metal Detector")
                            ActiveTool.LIGHT -> tr("حساس الإضاءة", "Light Meter")
                            ActiveTool.WEATHER -> tr("الطقس ١٦ يوماً", "16-Day Weather")
                            ActiveTool.CONVERTER_SETTINGS -> tr("الإعدادات والمحول", "Settings & Converter")
                            ActiveTool.HUB -> ""
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            when (activeTool) {
                ActiveTool.COMPASS -> CompassAndQiblaView(
                    uiState = uiState,
                    reading = compassReading,
                    onSetActive = onSetCompassActive,
                    onRefreshLocation = onRefreshLocation,
                    onUseGovernorateLocation = onClearCustomLocation,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.MORSE -> MorseTorchView(
                    state = morseState,
                    numeralStyle = uiState.preferences.numeralStyle,
                    encodePreview = onEncodeMorsePreview,
                    onStart = onStartMorse,
                    onStop = onStopMorse,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.METAL -> MetalDetectorView(
                    reading = metalReading,
                    numeralStyle = uiState.preferences.numeralStyle,
                    onSetActive = onSetMetalActive,
                    onCalibrate = onCalibrateMetal,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.LIGHT -> LightMeterView(
                    reading = lightReading,
                    numeralStyle = uiState.preferences.numeralStyle,
                    onSetActive = onSetLightActive,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.WEATHER -> ExtendedWeatherScreen(
                    weatherState = weatherState,
                    governorate = uiState.preferences.governorate,
                    numeralStyle = uiState.preferences.numeralStyle,
                    onSelectGovernorate = onSelectGovernorate,
                    onRefresh = onRefreshWeather,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.CONVERTER_SETTINGS -> ToolsAndSettingsScreen(
                    uiState = uiState,
                    homeTelemetry = homeTelemetry,
                    userDisplayName = userDisplayName,
                    userFriendCode = userFriendCode,
                    accountUid = accountUid,
                    accountEmail = accountEmail,
                    onSaveHomeLocation = onSaveHomeLocation,
                    onToggleHomeAlerts = onToggleHomeAlerts,
                    onCheckHomeNow = onCheckHomeNow,
                    onClearHomeLocation = onClearHomeLocation,
                    onEnablePinLock = onEnablePinLock,
                    onDisablePinLock = onDisablePinLock,
                    onSignOut = onSignOut,
                    onSetLanguage = onSetLanguage,
                    onSetConverterDirection = onSetConverterDirection,
                    onStepGregorianConverter = onStepGregorianConverter,
                    onSetGregorianMonth = onSetGregorianMonth,
                    onStepHijriConverter = onStepHijriConverter,
                    onSetHijriMonth = onSetHijriMonth,
                    onOpenDateInAlmanac = onOpenDateInAlmanac,
                    onSelectGovernorate = onSelectGovernorate,
                    onSetHijriOffset = onSetHijriOffset,
                    onSetWeekStartDay = onSetWeekStartDay,
                    onSetNumeralStyle = onSetNumeralStyle,
                    onSetThemeMode = onSetThemeMode,
                    modifier = Modifier.weight(1f)
                )
                ActiveTool.HUB -> Unit
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 86.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tools_banner_1797606210299),
                    contentDescription = tr(
                        "إسطرلاب وبوصلة نحاسية دمشقية على الحجر الأبلق",
                        "Damascene brass astrolabe and compass on ablaq stone"
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x99122A1E), Color(0xCC122A1E))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = tr("أدوات رفيقي الميدانية", "Rafeeqi Field Tools"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFFFBF7EE)
                    )
                    Text(
                        text = tr(
                            "القبلة والبوصلة • المصباح مورس • الحساسات • الإعدادات",
                            "Compass • Morse Torch • Sensors • Settings"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFE5C165)
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                val columns = if (maxWidth >= 600.dp) 3 else 2
                val rows = toolTiles.chunked(columns)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                ToolDashboardCard(
                                    spec = item,
                                    onClick = { activeTool = item.tool },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    LiquidGlassCard(
                        tintColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.56f),
                        contentPadding = PaddingValues(16.dp),
                        onClick = { activeTool = ActiveTool.CONVERTER_SETTINGS }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = tr("الإعدادات، اللغة، القفل، وحارس المنزل", "Settings, Language, PIN Lock & Home Guard"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    val appLang = LocalAppLanguage.current
                                    Text(
                                        text = "${tr("المحافظة", "Governorate")}: ${uiState.preferences.governorate.localizedName(appLang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Text(
                                text = tr("فتح", "Open"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = tr("صناعة بواسطة مالك خلوف", "Made by Malek Khallouf"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolDashboardCard(
    spec: ToolTileSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .height(148.dp)
            .testTag(spec.testTag),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = tr(spec.titleAr, spec.titleEn),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(
                    text = tr(spec.titleAr, spec.titleEn),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(spec.descAr, spec.descEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

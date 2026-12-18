package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.calendar.SyrianGovernorate
import com.example.data.AppLanguage
import com.example.ui.WeatherLoadState
import com.example.ui.components.GovernoratePickerSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr
import com.example.weather.WeatherRepository

@Composable
fun HomeWeatherSummaryCard(
    weatherState: WeatherLoadState,
    governorate: SyrianGovernorate,
    numeralStyle: NumeralStyle,
    onRefresh: () -> Unit,
    onOpenFullForecast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    LiquidGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpenFullForecast
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WbSunny,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val appLang = LocalAppLanguage.current
                Text(
                    text = "${tr("الطقس", "Weather")} — ${governorate.localizedName(appLang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_weather_home_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = tr("تحديث الطقس", "Refresh weather"),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        when (weatherState) {
            WeatherLoadState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        text = tr("جاري جلب نشرة الطقس...", "Loading city forecast..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is WeatherLoadState.Error -> {
                Text(
                    text = weatherState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            is WeatherLoadState.Success -> {
                val r = weatherState.report
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = weatherIconForCode(r.currentCode),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${SyrianCalendarEngine.formatDigits(r.currentTempC, numeralStyle)}°C",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = WeatherRepository.describeWmoCode(r.currentCode, isEnglish),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = tr("نشرة ١٦ يوماً ←", "16-Day Forecast →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExtendedWeatherScreen(
    weatherState: WeatherLoadState,
    governorate: SyrianGovernorate,
    numeralStyle: NumeralStyle,
    onSelectGovernorate: (SyrianGovernorate) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGovSheet by remember { mutableStateOf(false) }
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH

    if (showGovSheet) {
        GovernoratePickerSheet(
            selectedGovernorate = governorate,
            onSelect = onSelectGovernorate,
            onDismiss = { showGovSheet = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 90.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clickable { showGovSheet = true }
                            .testTag("weather_city_picker")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            val appLang = LocalAppLanguage.current
                            Text(
                                text = governorate.localizedName(appLang),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = tr("تحديث", "Refresh"))
                    }
                }

                when (weatherState) {
                    WeatherLoadState.Loading -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularProgressIndicator()
                    }
                    is WeatherLoadState.Error -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(weatherState.message, color = MaterialTheme.colorScheme.tertiary)
                        TextButton(onClick = onRefresh) { Text(tr("إعادة المحاولة", "Retry")) }
                    }
                    is WeatherLoadState.Success -> {
                        val r = weatherState.report
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = weatherIconForCode(r.currentCode),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${SyrianCalendarEngine.formatDigits(r.currentTempC, numeralStyle)}°C",
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = WeatherRepository.describeWmoCode(r.currentCode, isEnglish),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${tr("المحسوسة", "Feels")}: ${SyrianCalendarEngine.formatDigits(r.feelsLikeC, numeralStyle)}°C",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${tr("الرطوبة", "Humidity")}: ${SyrianCalendarEngine.formatDigits(r.humidityPercent, numeralStyle)}${tr("٪", "%")}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${tr("الرياح", "Wind")}: ${SyrianCalendarEngine.formatDigits(r.windKmh, numeralStyle)} km/h",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            if (weatherState is WeatherLoadState.Success) {
                LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = tr("توقعات الطقس لـ ١٦ يوماً قادمة", "Extended 16-Day City Forecast"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    weatherState.report.forecastDays.forEachIndexed { idx, day ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(
                                    imageVector = weatherIconForCode(day.weatherCode),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = day.isoDate,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = WeatherRepository.describeWmoCode(day.weatherCode, isEnglish),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${SyrianCalendarEngine.formatDigits(day.precipPercent, numeralStyle)}${tr("٪", "%")}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${SyrianCalendarEngine.formatDigits(day.maxTempC, numeralStyle)}° / ${SyrianCalendarEngine.formatDigits(day.minTempC, numeralStyle)}°",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun weatherIconForCode(code: Int): ImageVector = when (code) {
    0 -> Icons.Outlined.WbSunny
    1, 2, 3, 45, 48 -> Icons.Outlined.Cloud
    71, 73, 75, 77, 85, 86 -> Icons.Outlined.AcUnit
    95, 96, 99 -> Icons.Outlined.Thunderstorm
    else -> Icons.Outlined.Grain
}

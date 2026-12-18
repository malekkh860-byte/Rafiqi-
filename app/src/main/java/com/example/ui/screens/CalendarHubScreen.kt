package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.GregorianDate
import com.example.calendar.SyrianGovernorate
import com.example.ui.RafeeqiUiState

@Composable
fun CalendarHubScreen(
    uiState: RafeeqiUiState,
    onThisDayState: com.example.ui.OnThisDayLoadState,
    weatherState: com.example.ui.WeatherLoadState,
    todayPrayerLog: com.example.data.PrayerLogDoc,
    userDisplayName: String,
    onRefreshFeed: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenWorshipTab: () -> Unit,
    onLockAppNow: () -> Unit,
    onStepDay: (Int) -> Unit,
    onGoToToday: () -> Unit,
    onSelectGovernorate: (SyrianGovernorate) -> Unit,
    onStepMonth: (Int) -> Unit,
    onJumpMonthToToday: () -> Unit,
    onSelectDate: (GregorianDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0=Today, 1=Month, 2=Crescent, 3=Weather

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
                        shape = SegmentedButtonDefaults.itemShape(0, 4),
                        modifier = Modifier.testTag("calendar_subtab_today")
                    ) {
                        Text(com.example.ui.theme.tr("اليوم", "Today"))
                    }
                    SegmentedButton(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 4),
                        modifier = Modifier.testTag("calendar_subtab_month")
                    ) {
                        Text(com.example.ui.theme.tr("الشهر", "Month"))
                    }
                    SegmentedButton(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 4),
                        modifier = Modifier.testTag("calendar_subtab_crescent")
                    ) {
                        Text(com.example.ui.theme.tr("الهلال", "Moon"))
                    }
                    SegmentedButton(
                        selected = subTab == 3,
                        onClick = { subTab = 3 },
                        shape = SegmentedButtonDefaults.itemShape(3, 4),
                        modifier = Modifier.testTag("calendar_subtab_weather")
                    ) {
                        Text(com.example.ui.theme.tr("الطقس", "Weather"))
                    }
                }
            }
        }

        when (subTab) {
            0 -> TodayAlmanacScreen(
                uiState = uiState,
                onThisDayState = onThisDayState,
                weatherState = weatherState,
                todayPrayerLog = todayPrayerLog,
                userDisplayName = userDisplayName,
                onRefreshFeed = onRefreshFeed,
                onRefreshWeather = onRefreshWeather,
                onOpenWeather = { subTab = 3 },
                onOpenWorshipTab = onOpenWorshipTab,
                onLockAppNow = onLockAppNow,
                onStepDay = onStepDay,
                onGoToToday = onGoToToday,
                onSelectGovernorate = onSelectGovernorate,
                modifier = Modifier.weight(1f)
            )
            1 -> MonthlyCalendarScreen(
                uiState = uiState,
                onStepMonth = onStepMonth,
                onJumpToToday = onJumpMonthToToday,
                onSelectDate = onSelectDate,
                onOpenSelectedInAlmanac = { subTab = 0 },
                modifier = Modifier.weight(1f)
            )
            2 -> CrescentObservatoryView(
                uiState = uiState,
                onStepDay = onStepDay,
                modifier = Modifier.weight(1f)
            )
            else -> ExtendedWeatherScreen(
                weatherState = weatherState,
                governorate = uiState.preferences.governorate,
                numeralStyle = uiState.preferences.numeralStyle,
                onSelectGovernorate = onSelectGovernorate,
                onRefresh = onRefreshWeather,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

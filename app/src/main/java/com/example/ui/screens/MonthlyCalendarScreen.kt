package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.CalendarMonthCell
import com.example.calendar.GregorianDate
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.ui.RafeeqiUiState
import com.example.ui.components.AblaqOrnamentStrip
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr
import java.util.Calendar

@Composable
fun MonthlyCalendarScreen(
    uiState: RafeeqiUiState,
    onStepMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (GregorianDate) -> Unit,
    onOpenSelectedInAlmanac: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val numeralStyle = uiState.preferences.numeralStyle
    val monthName = SyrianCalendarEngine.localizedSyriacMonth(uiState.displayedMonth, appLang)
    val yearFormatted = SyrianCalendarEngine.formatDigits(uiState.displayedYear, numeralStyle)
    val weekHeaders = SyrianCalendarEngine.orderedWeekDays(uiState.preferences.weekStartDay, appLang)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$monthName $yearFormatted",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val firstCellHijri = uiState.monthGrid.firstOrNull { it.isCurrentMonth }?.hijri
                        val lastCellHijri = uiState.monthGrid.lastOrNull { it.isCurrentMonth }?.hijri
                        if (firstCellHijri != null && lastCellHijri != null) {
                            val hijriEra = tr("هـ", "AH")
                            val hijriRange = if (firstCellHijri.month == lastCellHijri.month) {
                                "${firstCellHijri.monthName} ${SyrianCalendarEngine.formatDigits(firstCellHijri.year, numeralStyle)} $hijriEra"
                            } else {
                                "${firstCellHijri.monthName} – ${lastCellHijri.monthName} ${SyrianCalendarEngine.formatDigits(lastCellHijri.year, numeralStyle)} $hijriEra"
                            }
                            Text(
                                text = hijriRange,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onJumpToToday,
                            modifier = Modifier.testTag("month_today_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Today,
                                contentDescription = tr("العودة لليوم", "Back to Today"),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = { onStepMonth(-1) },
                            modifier = Modifier.testTag("prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = tr("الشهر السابق", "Previous Month"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onStepMonth(1) },
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = tr("الشهر التالي", "Next Month"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        MonthGridCard(
                            weekHeaders = weekHeaders,
                            cells = uiState.monthGrid,
                            selectedDate = uiState.selectedDate,
                            numeralStyle = numeralStyle,
                            onSelectDate = onSelectDate,
                            modifier = Modifier.weight(1.2f)
                        )
                        Column(
                            modifier = Modifier.weight(0.8f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SelectedDaySummaryCard(
                                uiState = uiState,
                                onOpenSelectedInAlmanac = onOpenSelectedInAlmanac
                            )
                            MonthOccasionsCard(
                                uiState = uiState,
                                onSelectDate = onSelectDate
                            )
                        }
                    }
                } else {
                    MonthGridCard(
                        weekHeaders = weekHeaders,
                        cells = uiState.monthGrid,
                        selectedDate = uiState.selectedDate,
                        numeralStyle = numeralStyle,
                        onSelectDate = onSelectDate,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SelectedDaySummaryCard(
                        uiState = uiState,
                        onOpenSelectedInAlmanac = onOpenSelectedInAlmanac
                    )
                    MonthOccasionsCard(
                        uiState = uiState,
                        onSelectDate = onSelectDate
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthGridCard(
    weekHeaders: List<Pair<Int, String>>,
    cells: List<CalendarMonthCell>,
    selectedDate: GregorianDate,
    numeralStyle: NumeralStyle,
    onSelectDate: (GregorianDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AblaqOrnamentStrip()
            Column(modifier = Modifier.padding(12.dp)) {
                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekHeaders.forEach { (dowConst, shortName) ->
                        val isFri = dowConst == Calendar.FRIDAY
                        Text(
                            text = shortName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isFri) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 6 rows x 7 columns
                val rows = cells.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { cell ->
                                CalendarCellView(
                                    cell = cell,
                                    isSelected = cell.gregorian == selectedDate,
                                    numeralStyle = numeralStyle,
                                    onClick = { onSelectDate(cell.gregorian) },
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
private fun CalendarCellView(
    cell: CalendarMonthCell,
    isSelected: Boolean,
    numeralStyle: NumeralStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRed = cell.isFriday || cell.isOfficialHoliday
    val bgColor = when {
        cell.isToday -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected && !cell.isToday -> MaterialTheme.colorScheme.secondary
        else -> Color.Transparent
    }
    val primaryTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.34f)
        isRed -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val hijriTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(MaterialTheme.shapes.small)
            .background(bgColor)
            .border(
                width = if (isSelected && !cell.isToday) 1.5.dp else 0.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.small
            )
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = SyrianCalendarEngine.formatDigits(cell.gregorian.day, numeralStyle),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (cell.isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = primaryTextColor
        )
        Text(
            text = SyrianCalendarEngine.formatDigits(cell.hijri.day, numeralStyle),
            style = MaterialTheme.typography.labelSmall,
            color = hijriTextColor
        )
        if (cell.hasOccasion) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        if (cell.isToday) MaterialTheme.colorScheme.onPrimary
                        else if (cell.isOfficialHoliday) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.secondary
                    )
            )
        }
    }
}

@Composable
private fun SelectedDaySummaryCard(
    uiState: RafeeqiUiState,
    onOpenSelectedInAlmanac: () -> Unit
) {
    val info = uiState.almanacInfo
    val style = uiState.preferences.numeralStyle
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("تفاصيل اليوم المحدد", "Selected Day Details"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${info.dayOfWeekName} — ${SyrianCalendarEngine.formatDigits(info.gregorian.day, style)} ${info.syriacMonthName} ${SyrianCalendarEngine.formatDigits(info.gregorian.year, style)} ${tr("م", "AD")}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${tr("الموافق", "Hijri:")} ${SyrianCalendarEngine.formatDigits(info.hijri.day, style)} ${info.hijri.monthName} ${SyrianCalendarEngine.formatDigits(info.hijri.year, style)} ${tr("هـ", "AH")} • ${info.syriacSeasonName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (info.occasions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = info.occasions.joinToString(" • ") { it.title },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onOpenSelectedInAlmanac,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_almanac_button")
            ) {
                Text(
                    text = tr("عرض ورقة اليوم", "Open Today Sheet"),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun MonthOccasionsCard(
    uiState: RafeeqiUiState,
    onSelectDate: (GregorianDate) -> Unit
) {
    val style = uiState.preferences.numeralStyle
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
                    imageVector = Icons.Outlined.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("مناسبات هذا الشهر", "Occasions This Month"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (uiState.monthOccasions.isEmpty()) {
                Text(
                    text = tr("لا توجد عطلات أو مناسبات مسجلة في هذا الشهر", "No recorded holidays or occasions this month"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                uiState.monthOccasions.forEach { (date, occasion) ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSelectDate(date) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (occasion.isOfficialHoliday) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    }
                                ) {
                                    Text(
                                        text = SyrianCalendarEngine.formatDigits(date.day, style),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (occasion.isOfficialHoliday) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = occasion.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (occasion.isOfficialHoliday) {
                                Text(
                                    text = tr("عطلة", "Holiday"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

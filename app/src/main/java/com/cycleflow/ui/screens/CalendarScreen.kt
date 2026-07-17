package com.cycleflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cycleflow.data.model.*
import com.cycleflow.ui.components.*
import com.cycleflow.ui.components.AdLabel
import com.cycleflow.ui.components.BannerAdView
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel
import java.util.*

@Composable
fun CalendarScreen(
    viewModel: CycleViewModel
) {
    val allPeriodLogs by viewModel.allPeriodLogs.collectAsState()
    val prediction by viewModel.prediction.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    var monthOffset by remember { mutableStateOf(0) }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)

    val periodDates = remember(allPeriodLogs) {
        allPeriodLogs.map { it.date }.toSet()
    }
    val periodFlowMap = remember(allPeriodLogs) {
        allPeriodLogs.associate { it.date to it.flowLevel }
    }

    val predictedPeriodDates = remember(prediction) {
        if (prediction != null) {
            val dates = mutableSetOf<String>()
            val periodLen = 5
            val nextPeriod = prediction!!.nextPeriodDate
            for (i in 0 until periodLen) {
                dates.add(DateUtils.addDays(nextPeriod, i))
            }
            dates
        } else emptySet()
    }

    val today = DateUtils.today()
    val daysInMonth = DateUtils.getMonthDays(year, month)
    val firstDayOfWeek = DateUtils.getFirstDayOfMonth(year, month)

    val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            CycleFlowTopBar(title = "Calendar")
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Month navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { monthOffset-- }) {
                            Icon(Icons.Filled.ChevronLeft, "Previous")
                        }
                        Text(
                            text = "${cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US)} $year",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { monthOffset++ }) {
                            Icon(Icons.Filled.ChevronRight, "Next")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Day names header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        dayNames.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Calendar grid
                    val totalCells = firstDayOfWeek - 1 + daysInMonth
                    val rows = (totalCells + 6) / 7

                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNumber = cellIndex - (firstDayOfWeek - 2)

                                if (dayNumber in 1..daysInMonth) {
                                    val dateStr = String.format(
                                        "%04d-%02d-%02d", year, month + 1, dayNumber
                                    )
                                    val isToday = dateStr == today
                                    val hasPeriod = dateStr in periodDates
                                    val isPredicted = dateStr in predictedPeriodDates && !hasPeriod
                                    val isSelected = dateStr == selectedDate
                                    val isFuture = DateUtils.isFuture(dateStr)

                                    val cellBg = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        hasPeriod -> Rose200
                                        isPredicted -> Rose100.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }

                                    val cellTextColor = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        hasPeriod -> Rose800
                                        isPredicted -> Rose400
                                        isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(cellBg)
                                            .clickable {
                                                viewModel.selectDate(dateStr)
                                                viewModel.setCurrentMonth(year, month)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNumber.toString(),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isToday || isSelected)
                                                        FontWeight.Bold else FontWeight.Normal,
                                                    color = cellTextColor
                                                )
                                            )
                                            if (isToday && !isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(40.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Legend
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LegendItem(color = Rose200, label = "Period")
                LegendItem(color = Rose100.copy(alpha = 0.5f), label = "Predicted")
                LegendItem(color = MaterialTheme.colorScheme.primary, label = "Selected")
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Selected date detail
        if (selectedDate.isNotEmpty()) {
            item {
                SectionHeader(DateUtils.formatDisplay(selectedDate))
            }

            val hasPeriod = selectedDate in periodDates
            val flowLevel = periodFlowMap[selectedDate]
            val isPredicted = selectedDate in predictedPeriodDates

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (hasPeriod && flowLevel != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.WaterDrop,
                                    contentDescription = null,
                                    tint = Rose500
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Flow: ${flowLevel.name}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        } else if (isPredicted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.WaterDrop,
                                    contentDescription = null,
                                    tint = Rose300
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Predicted period",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Rose400
                                )
                            }
                        } else {
                            Text(
                                text = "No data for this date",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray400
                            )
                        }

                        if (prediction != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val cycleDay = DateUtils.daysBetween(
                                allPeriodLogs.map { it.date }.minOrNull() ?: today,
                                selectedDate
                            ) + 1
                            if (cycleDay > 0 && cycleDay <= 45) {
                                Text(
                                    text = "Cycle Day $cycleDay",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Gray500
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Legend for flow levels
        item {
            SectionHeader("Flow Legend")
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    FlowLevel.LIGHT to "Light",
                    FlowLevel.MEDIUM to "Medium",
                    FlowLevel.HEAVY to "Heavy",
                    FlowLevel.VERY_HEAVY to "Very Heavy"
                ).forEach { (level, label) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Rose100
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Rose700
                        )
                    }
                }
            }
        }

        // Banner Ad
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdLabel()
                BannerAdView()
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun LegendItem(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Gray500
        )
    }
}

@Composable
fun CycleDayIndicator(
    cycleDay: Int,
    totalDays: Int,
    currentPhase: CyclePhase,
    modifier: Modifier = Modifier
) {
    val phaseColors = mapOf(
        CyclePhase.MENSTRUAL to MenstrualColor,
        CyclePhase.FOLLICULAR to FollicularColor,
        CyclePhase.OVULATORY to OvulatoryColor,
        CyclePhase.LUTEAL to LutealColor
    )

    val phaseDays = mapOf(
        CyclePhase.MENSTRUAL to 5,
        CyclePhase.FOLLICULAR to 8,
        CyclePhase.OVULATORY to 1,
        CyclePhase.LUTEAL to 14
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Cycle Progress",
                style = MaterialTheme.typography.labelMedium,
                color = Gray500
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                var accumulated = 0
                CyclePhase.entries.forEach { phase ->
                    val days = phaseDays[phase] ?: 0
                    val ratio = days.toFloat() / totalDays
                    val isActive = phase == currentPhase
                    Box(
                        modifier = Modifier
                            .weight(ratio)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isActive) phaseColors[phase]!!
                                else phaseColors[phase]!!.copy(alpha = 0.3f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarLegendItem(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Gray500
        )
    }
}

package com.cycleflow.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cycleflow.ai.CyclePredictor
import com.cycleflow.data.model.*
import com.cycleflow.ui.components.*
import com.cycleflow.ui.components.AdLabel
import com.cycleflow.ui.components.BannerAdView
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CycleViewModel,
    onNavigateToTrack: () -> Unit,
    onNavigateToTools: () -> Unit = {}
) {
    val profile by viewModel.userProfile.collectAsState()
    val prediction by viewModel.prediction.collectAsState()
    val fertility by viewModel.fertilityPrediction.collectAsState()
    val pregnancy by viewModel.pregnancyProgress.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val stats by viewModel.cycleStats.collectAsState()
    val todayPeriod by viewModel.todayPeriodLog.collectAsState()
    val todayMood by viewModel.todayMoodLog.collectAsState()
    val gamification by viewModel.gamification.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()

    val today = DateUtils.today()
    val profileData = profile

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cycle Flow",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                // Notifications bell
                Box {
                    IconButton(onClick = { viewModel.showNotificationCenter() }) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground)
                    }
                    if (unreadCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = Rose500,
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-2).dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (unreadCount > 9) "9+" else "$unreadCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontSize = 9.sp
                                )
        }
    }
}

@Composable
private fun GamificationBar(
    points: Int,
    streak: Int,
    level: Int,
    unreadCount: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Level
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Surface(shape = CircleShape, color = Purple500.copy(alpha = 0.12f), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$level", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Purple500))
                    }
                }
                Text("Level", style = MaterialTheme.typography.labelSmall, color = Gray500)
            }
            // Points
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Orange400, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("$points", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Orange400))
                }
                Text("Points", style = MaterialTheme.typography.labelSmall, color = Gray500)
            }
            // Streak
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Orange400, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("$streak", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Orange400))
                }
                Text("Streak", style = MaterialTheme.typography.labelSmall, color = Gray500)
            }
        }
    }
}
                }
            }
        }

        // Gamification Bar
        if (gamification != null) {
            item {
                GamificationBar(
                    points = gamification!!.totalPoints,
                    streak = gamification!!.currentStreak,
                    level = gamification!!.level,
                    unreadCount = unreadCount
                )
            }
        }

        if (profileData?.appMode == AppMode.PREGNANCY && pregnancy != null) {
            item { PregnancyCard(pregnancy!!, profileData) }
        }

        item {
            if (prediction != null) {
                PhaseCard(
                    phase = prediction!!.currentPhase,
                    cycleDay = prediction!!.cycleDay,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item {
            if (profileData?.appMode != AppMode.PREGNANCY) {
                if (prediction != null) {
                    PredictionCards(
                        prediction = prediction!!,
                        fertility = fertility,
                        stats = stats
                    )
                }
            }
        }

        item {
            TodayQuickActions(
                date = today,
                hasPeriod = todayPeriod != null,
                todayMood = todayMood,
                hasPrediction = prediction != null,
                daysUntil = prediction?.daysUntilNextPeriod ?: 0,
                onLogPeriod = { viewModel.showLogSheet() },
                onLogMood = { viewModel.showLogSheet() },
                onLogSymptom = { viewModel.showLogSheet() },
                onNavigateToTrack = onNavigateToTrack
            )
        }

        item {
            FertilityWindowCard(
                fertility = fertility,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (insights.isNotEmpty()) {
            item {
                SectionHeader("Health Insights")
            }
            val visibleInsights = insights.take(3)
            items(visibleInsights) { insight ->
                InsightCard(
                    insight = insight,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Health Tools Section
        item {
            SectionHeader("Health Tools")
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onNavigateToTools),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Purple50
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Purple500.copy(alpha = 0.15f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Handyman,
                                contentDescription = null,
                                tint = Purple500,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "42 Health Tools",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Purple700
                        )
                        Text(
                            text = "Calculators, checkers, guides & more",
                            style = MaterialTheme.typography.bodySmall,
                            color = Purple400
                        )
                    }
                    Icon(
                        Icons.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = Purple400,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Rewarded Ad: Earn Bonus Points
        if (gamification != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { viewModel.showRewardedBonusPrompt() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Earn Bonus Points!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Watch a short ad to earn +25 points",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Rewarded Interstitial Ad: Premium Bonus Points
        if (gamification != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { viewModel.showRewardedInterstitialPrompt() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Premium Bonus!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Watch a premium ad to earn +50 points",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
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
private fun PregnancyCard(
    progress: CyclePredictor.PregnancyProgress,
    profile: UserProfile
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Pink100
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = Pink500,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pregnancy",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Pink700
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Week ${progress.currentWeek}",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Pink700
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Day ${progress.currentDay}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Pink500
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Pink200
                ) {
                    Text(
                        text = "Trimester ${progress.trimester}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Pink700
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = null,
                    tint = Green500,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Baby size: ${progress.babySize}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = progress.babyComparison,
                style = MaterialTheme.typography.bodyMedium,
                color = Gray600
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = progress.milestone,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Purple500
            )

            if (profile.pregnancyDueDate.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = Gray500,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Due: ${DateUtils.formatDisplay(profile.pregnancyDueDate)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray600
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${progress.weeksRemaining} weeks left",
                        style = MaterialTheme.typography.labelLarge,
                        color = Pink500
                    )
                }
            }
        }
    }
}

@Composable
private fun PredictionCards(
    prediction: CyclePredictor.PredictionResult,
    fertility: CyclePredictor.FertilityPrediction?,
    stats: CycleStats?
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Next Period",
                value = DateUtils.formatDay(prediction.nextPeriodDate),
                subtitle = DateUtils.formatMonth(prediction.nextPeriodDate),
                color = Rose500,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Ovulation",
                value = DateUtils.formatDay(prediction.ovulationDate),
                subtitle = DateUtils.formatMonth(prediction.ovulationDate),
                color = Purple500,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Cycle Day",
                value = "#${prediction.cycleDay}",
                subtitle = "${prediction.daysUntilNextPeriod}d until period",
                color = if (prediction.currentPhase == CyclePhase.OVULATORY) Purple500
                else MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        if (stats != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Avg Cycle",
                    value = "${stats.averageCycleLength.toInt()}d",
                    subtitle = "${stats.totalCyclesTracked} cycles tracked",
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Avg Period",
                    value = "${stats.averagePeriodLength.toInt()}d",
                    subtitle = if (prediction.confidence > 0.5f)
                        "${(prediction.confidence * 100).toInt()}% accuracy"
                    else "Needs more data",
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun TodayQuickActions(
    date: String,
    hasPeriod: Boolean,
    todayMood: MoodLog?,
    hasPrediction: Boolean,
    daysUntil: Int,
    onLogPeriod: () -> Unit,
    onLogMood: () -> Unit,
    onLogSymptom: () -> Unit,
    onNavigateToTrack: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtils.formatDisplay(date),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (hasPeriod) {
                        Text(
                            text = "Period is active",
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose500
                        )
                    } else if (hasPrediction && daysUntil <= 5 && daysUntil > 0) {
                        Text(
                            text = "Period expected in $daysUntil days",
                            style = MaterialTheme.typography.bodySmall,
                            color = Orange400
                        )
                    } else {
                        Text(
                            text = "No period today",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray400
                        )
                    }
                }
                if (todayMood != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = todayMood.mood.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    icon = Icons.Filled.WaterDrop,
                    label = "Period",
                    color = Rose500,
                    onClick = onLogPeriod,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = Icons.Filled.Favorite,
                    label = "Mood",
                    color = Pink400,
                    onClick = onLogMood,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = Icons.Filled.MonitorHeart,
                    label = "Symptom",
                    color = Purple400,
                    onClick = onLogSymptom,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = Icons.Filled.Add,
                    label = "More",
                    color = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToTrack,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.15f),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FertilityWindowCard(
    fertility: CyclePredictor.FertilityPrediction?,
    modifier: Modifier = Modifier
) {
    if (fertility == null) return

    val color = if (fertility.inFertileWindow) Green400 else Gray300
    val title = if (fertility.inFertileWindow) "Fertile Window Active"
    else "Next Fertile Window"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (fertility.inFertileWindow)
                Green50 else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (fertility.inFertileWindow) Icons.Filled.Eco else Icons.Outlined.Eco,
                contentDescription = null,
                tint = if (fertility.inFertileWindow) Green500 else Gray400,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                val windowText = if (fertility.inFertileWindow) {
                    "Ends ${DateUtils.formatDisplay(fertility.fertileWindowEnd)}"
                } else {
                    "${DateUtils.formatDisplay(fertility.fertileWindowStart)} - ${
                        DateUtils.formatDisplay(fertility.fertileWindowEnd)
                    }"
                }
                Text(
                    text = windowText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (fertility.inFertileWindow) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Green400.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${(fertility.conceptionProbability * 100).toInt()}%",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Green700
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}

@Composable
fun InsightCard(
    insight: HealthInsight,
    modifier: Modifier = Modifier
) {
    val color = when (insight.priority) {
        InsightPriority.HIGH -> Orange400
        InsightPriority.MEDIUM -> Blue400
        InsightPriority.LOW -> Gray400
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = insight.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

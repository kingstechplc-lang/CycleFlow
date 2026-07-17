package com.cycleflow.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.cycleflow.data.model.*
import com.cycleflow.ui.components.*
import com.cycleflow.ui.components.AdLabel
import com.cycleflow.ui.components.BannerAdView
import com.cycleflow.ui.components.NativeAdCard
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    viewModel: CycleViewModel
) {
    val insights by viewModel.insights.collectAsState()
    val stats by viewModel.cycleStats.collectAsState()
    val prediction by viewModel.prediction.collectAsState()
    val fertility by viewModel.fertilityPrediction.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CycleFlowTopBar(title = "Insights")
        }

        // Cycle Stats Overview
        if (stats != null) {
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
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Cycle Statistics",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatItem(
                                value = "${stats!!.averageCycleLength.roundToInt()}d",
                                label = "Avg Cycle",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                value = "${stats!!.averagePeriodLength.roundToInt()}d",
                                label = "Avg Period",
                                color = Rose500,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                value = "${stats!!.totalCyclesTracked}",
                                label = "Cycles",
                                color = Purple500,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatItem(
                                value = "${stats!!.shortestCycle}d",
                                label = "Shortest",
                                color = Orange400,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                value = "${stats!!.longestCycle}d",
                                label = "Longest",
                                color = Orange400,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                value = "${stats!!.averageCycleVariation.roundToInt()}d",
                                label = "Variation",
                                color = Blue400,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Prediction Accuracy
        if (prediction != null) {
            item {
                PredictionAccuracyCard(prediction!!)
            }
        }

        // Fertility Insights
        if (fertility != null) {
            item {
                FertilityInsightCard(fertility!!)
            }
        }

        // Phase Education
        item {
            SectionHeader("Cycle Phase Education")
        }

        item {
            PhaseEducationCard(
                phase = CyclePhase.MENSTRUAL,
                color = MenstrualColor,
                icon = Icons.Filled.WaterDrop,
                title = "Menstrual Phase",
                duration = "Days 1-5",
                description = "The uterine lining sheds. Rest, hydration, and gentle exercise are beneficial. Iron-rich foods help replenish energy."
            )
        }

        item {
            PhaseEducationCard(
                phase = CyclePhase.FOLLICULAR,
                color = FollicularColor,
                icon = Icons.Filled.TrendingUp,
                title = "Follicular Phase",
                duration = "Days 6-14",
                description = "Energy rises as estrogen increases. A great time for creative projects, social activities, and high-intensity workouts."
            )
        }

        item {
            PhaseEducationCard(
                phase = CyclePhase.OVULATORY,
                color = OvulatoryColor,
                icon = Icons.Filled.Eco,
                title = "Ovulatory Phase",
                duration = "Days 15-17",
                description = "Peak fertility window. Estrogen peaks and LH surges. Communication and confidence are at their best. Most fertile time."
            )
        }

        item {
            PhaseEducationCard(
                phase = CyclePhase.LUTEAL,
                color = LutealColor,
                icon = Icons.Filled.SelfImprovement,
                title = "Luteal Phase",
                duration = "Days 18-28",
                description = "Progesterone rises. Focus inward with self-care. Light exercise and relaxing activities help manage PMS symptoms."
            )
        }

        // Health Insights
        if (insights.isNotEmpty()) {
            item {
                SectionHeader("Personalized Insights")
            }
            items(insights) { insight ->
                InsightCard(
                    insight = insight,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Empty state
        if (stats == null && insights.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.Insights,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Gray400
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Start tracking to see insights",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Gray500
                        )
                        Text(
                            text = "Log your period, symptoms, and mood daily",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray400
                        )
                    }
                }
            }
        }

        // Native Ad
        item {
            NativeAdCard(modifier = Modifier.padding(horizontal = 16.dp))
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
private fun StatItem(
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PredictionAccuracyCard(prediction: com.cycleflow.ai.CyclePredictor.PredictionResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Prediction Confidence",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { prediction.confidence },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (prediction.confidence > 0.7f) Green500
                    else if (prediction.confidence > 0.4f) Orange400
                    else Gray400,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "${(prediction.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (prediction.confidence > 0.7f) Green500
                    else if (prediction.confidence > 0.4f) Orange400
                    else Gray400
                )
            )
        }
    }
}

@Composable
private fun FertilityInsightCard(fertility: com.cycleflow.ai.CyclePredictor.FertilityPrediction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (fertility.inFertileWindow) Green50
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Fertility Insights",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (fertility.inFertileWindow) Icons.Filled.Eco
                    else Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = if (fertility.inFertileWindow) Green500 else Gray400
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (fertility.inFertileWindow) "Fertile window is active!"
                    else "Fertile window starts ${DateUtils.formatDisplay(fertility.fertileWindowStart)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ovulation: ${DateUtils.formatDisplay(fertility.ovulationDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Fertile window: ${DateUtils.formatDisplay(fertility.fertileWindowStart)} - ${
                    DateUtils.formatDisplay(fertility.fertileWindowEnd)
                }",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (fertility.inFertileWindow) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${fertility.daysLeftInWindow} days remaining in window",
                    style = MaterialTheme.typography.labelMedium,
                    color = Green600,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PhaseEducationCard(
    phase: CyclePhase,
    color: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    duration: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
                    .height(64.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = duration,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = color
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

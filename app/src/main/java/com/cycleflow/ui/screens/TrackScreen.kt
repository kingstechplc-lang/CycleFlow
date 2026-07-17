package com.cycleflow.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cycleflow.data.model.*
import com.cycleflow.ui.components.CycleFlowTopBar
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TrackScreen(
    viewModel: CycleViewModel
) {
    val today = DateUtils.today()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val todayPeriod by viewModel.todayPeriodLog.collectAsState()
    val todaySymptomLogs by viewModel.todaySymptomLogs.collectAsState()
    val todayMood by viewModel.todayMoodLog.collectAsState()
    val todayDaily by viewModel.todayDailyLog.collectAsState()

    val date = if (selectedDate.isNotEmpty()) selectedDate else today

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Period", "Symptoms", "Mood", "Health")

    var selectedFlow by remember { mutableStateOf(FlowLevel.MEDIUM) }
    var periodNotes by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("") }
    var sleep by remember { mutableStateOf("") }
    var intercourse by remember { mutableStateOf(false) }
    var healthNotes by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(todayPeriod) {
        if (todayPeriod != null) {
            selectedFlow = todayPeriod!!.flowLevel
            periodNotes = todayPeriod!!.notes
        }
    }

    LaunchedEffect(todayDaily) {
        if (todayDaily != null) {
            weight = todayDaily!!.weight?.toString() ?: ""
            temperature = todayDaily!!.temperature?.toString() ?: ""
            sleep = todayDaily!!.sleepHours?.toString() ?: ""
            intercourse = todayDaily!!.intercourseLogged
            healthNotes = todayDaily!!.notes
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            CycleFlowTopBar(title = "Track")
        }

        item {
            Text(
                text = DateUtils.formatDisplay(date),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Tab Row
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Period Tab
        if (selectedTab == 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Rose50
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = Rose500,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Log Period",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Rose700
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Flow Level",
                            style = MaterialTheme.typography.titleSmall,
                            color = Rose700
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowLevel.entries.forEach { level ->
                                val isSelected = selectedFlow == level
                                val levelColor = when (level) {
                                    FlowLevel.NONE -> Gray300
                                    FlowLevel.LIGHT -> Rose200
                                    FlowLevel.MEDIUM -> Rose400
                                    FlowLevel.HEAVY -> Rose600
                                    FlowLevel.VERY_HEAVY -> Rose800
                                }
                                val levelLabel = when (level) {
                                    FlowLevel.NONE -> "None"
                                    FlowLevel.LIGHT -> "Light"
                                    FlowLevel.MEDIUM -> "Med"
                                    FlowLevel.HEAVY -> "Heavy"
                                    FlowLevel.VERY_HEAVY -> "V.Heavy"
                                }

                                Column(
                                    modifier = Modifier.clickable { selectedFlow = level },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) levelColor
                                        else levelColor.copy(alpha = 0.3f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = levelLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                        else Gray400
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = periodNotes,
                            onValueChange = { periodNotes = it },
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Rose400,
                                unfocusedBorderColor = Rose200
                            ),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.logPeriodWithGamification(date, selectedFlow, periodNotes)
                                showSuccess = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Rose500
                            )
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Period Log")
                        }

                        if (todayPeriod != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { viewModel.deletePeriod(date) },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Symptoms Tab
        if (selectedTab == 1) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Purple50
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.MonitorHeart,
                                contentDescription = null,
                                tint = Purple500,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Log Symptoms",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Purple700
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val symptoms = SymptomType.entries.filter { it != SymptomType.OTHER }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(symptoms) { symptom ->
                                val isLogged = todaySymptomLogs.any { it.type == symptom }
                                SymptomButton(
                                    type = symptom,
                                    isSelected = isLogged,
                                    onClick = {
                                        if (!isLogged) {
                                            viewModel.logSymptomWithGamification(date, symptom, 3)
                                        }
                                    }
                                )
                            }
                        }

                        if (todaySymptomLogs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Logged: ${todaySymptomLogs.size} symptoms",
                                style = MaterialTheme.typography.bodySmall,
                                color = Purple500
                            )
                        }
                    }
                }
            }
        }

        // Mood Tab
        if (selectedTab == 2) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Pink50
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Pink400,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Log Mood",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Pink700
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val moods = MoodType.entries
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(moods) { mood ->
                                val isSelected = todayMood?.mood == mood
                                val moodIcon = when (mood) {
                                    MoodType.HAPPY -> Icons.Filled.SentimentSatisfied
                                    MoodType.SAD -> Icons.Filled.SentimentDissatisfied
                                    MoodType.ANXIOUS -> Icons.Filled.Psychology
                                    MoodType.IRRITABLE -> Icons.Filled.MoodBad
                                    MoodType.CALM -> Icons.Filled.SelfImprovement
                                    MoodType.ENERGETIC -> Icons.Filled.Bolt
                                    MoodType.TIRED -> Icons.Filled.Bedtime
                                    MoodType.EMOTIONAL -> Icons.Filled.WaterDrop
                                    MoodType.FOCUSED -> Icons.Filled.Target
                                    MoodType.CONFIDENT -> Icons.Filled.Star
                                }

                                Column(
                                    modifier = Modifier
                                        .clickable { viewModel.logMoodWithGamification(date, mood) },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) Pink300
                                        else Pink100.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = moodIcon,
                                                contentDescription = mood.name,
                                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                else Pink600,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = mood.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Pink700 else Gray500
                                    )
                                }
                            }
                        }

                        if (todayMood != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Current mood: ${todayMood!!.mood.name}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Pink700
                            )
                        }
                    }
                }
            }
        }

        // Health Tab
        if (selectedTab == 3) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Teal50
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.MonitorHeart,
                                contentDescription = null,
                                tint = Teal500,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Health Metrics",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Teal700
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = weight,
                                onValueChange = { weight = it },
                                label = { Text("Weight (kg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = temperature,
                                onValueChange = { temperature = it },
                                label = { Text("Temp (°C)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = sleep,
                            onValueChange = { sleep = it },
                            label = { Text("Sleep (hours)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { intercourse = !intercourse }
                        ) {
                            Checkbox(
                                checked = intercourse,
                                onCheckedChange = { intercourse = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Teal500
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Logged intercourse",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = healthNotes,
                            onValueChange = { healthNotes = it },
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.logDailyWithGamification(
                                    date = date,
                                    weight = weight.toFloatOrNull(),
                                    temperature = temperature.toFloatOrNull(),
                                    sleep = sleep.toFloatOrNull(),
                                    intercourse = intercourse,
                                    notes = healthNotes
                                )
                                showSuccess = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal500
                            )
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Health Log")
                        }
                    }
                }
            }
        }

        // Success snackbar
        if (showSuccess) {
            item {
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(2000)
                    showSuccess = false
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Green100)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Green500
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Saved successfully!",
                            color = Green700,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SymptomButton(
    type: SymptomType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icons = mapOf(
        SymptomType.CRAMP to Icons.Filled.FlashOn,
        SymptomType.HEADACHE to Icons.Filled.Lightbulb,
        SymptomType.BLOATING to Icons.Filled.Circle,
        SymptomType.FATIGUE to Icons.Filled.Bedtime,
        SymptomType.NAUSEA to Icons.Filled.Sick,
        SymptomType.BACK_PAIN to Icons.Filled.Healing,
        SymptomType.BREAST_TENDERNESS to Icons.Filled.Favorite,
        SymptomType.ACNE to Icons.Filled.FiberManualRecord,
        SymptomType.INSOMNIA to Icons.Filled.NightsStay,
        SymptomType.CRAVING to Icons.Filled.Restaurant,
        SymptomType.DIZZINESS to Icons.Filled.BlurOn,
        SymptomType.SPOTTING to Icons.Filled.WaterDrop,
    )

    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) Purple300 else Purple100.copy(alpha = 0.4f),
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icons[type] ?: Icons.Filled.Circle,
                    contentDescription = type.name,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else Purple600,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = type.name.lowercase()
                .replace("_", " ")
                .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) Purple700 else Gray500,
            maxLines = 2
        )
    }
}

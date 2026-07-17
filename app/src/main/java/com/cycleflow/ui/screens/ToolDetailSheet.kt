package com.cycleflow.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cycleflow.data.HealthTool
import com.cycleflow.data.ToolType
import androidx.compose.ui.graphics.Color
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ToolDetailContent(
    tool: HealthTool,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tool.color.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(tool.icon, contentDescription = null, tint = tool.color, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tool.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text(tool.description, style = MaterialTheme.typography.bodySmall, color = Gray500)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, "Close")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (tool.type) {
            ToolType.CALCULATOR -> CalculatorToolContent(tool)
            ToolType.TIMER -> TimerToolContent(tool)
            ToolType.COUNTER -> CounterToolContent(tool)
            ToolType.CHECKLIST -> ChecklistToolContent(tool)
            ToolType.QUIZ -> QuizToolContent(tool)
            ToolType.INFO -> InfoToolContent(tool)
            ToolType.GUIDE -> GuideToolContent(tool)
            ToolType.JOURNAL -> JournalToolContent(tool)
        }
    }
}

@Composable
private fun CalculatorToolContent(tool: HealthTool) {
    when (tool.id) {
        1 -> PeriodPredictorCalc()
        2 -> OvulationCalc()
        3 -> FertilityWindowCalc()
        4 -> CycleLengthAnalyzer()
        9 -> DueDateCalc()
        10 -> ConceptionDateCalc()
        15 -> WeightGainCalc()
        16 -> GestationalAgeCalc()
        17 -> BMICalc()
        18 -> BMRCalc()
        19 -> CalorieCalc()
        20 -> WaterIntakeCalc()
        21 -> SleepCalc()
        22 -> IronIntakeCalc()
        23 -> MacroCalc()
        else -> GenericCalculatorTool(tool)
    }
}

// ============ CYCLE CALCULATORS ============

@Composable
private fun PeriodPredictorCalc() {
    var lmp by remember { mutableStateOf("") }
    var cycleLen by remember { mutableStateOf("28") }
    var result by remember { mutableStateOf<List<String>?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = lmp, onValueChange = { lmp = it }, label = { Text("Last Period (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
            placeholder = { Text("e.g. 2024-01-15") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = cycleLen, onValueChange = { cycleLen = it }, label = { Text("Cycle Length (days)") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val start = lmp.ifEmpty { return@Button }
            val cl = cycleLen.toIntOrNull() ?: return@Button
            result = (1..3).map { DateUtils.addDays(start, cl * it) }
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Rose500)) { Text("Predict Periods") }
        result?.let { dates ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Rose50)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Next 3 Periods", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    dates.forEachIndexed { i, date ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = Rose500, modifier = Modifier.size(28.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text("${i + 1}", color = Color.White, fontSize = 12.sp) }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(DateUtils.formatDisplay(date), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OvulationCalc() {
    var lmp by remember { mutableStateOf("") }
    var cycleLen by remember { mutableStateOf("28") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = lmp, onValueChange = { lmp = it }, label = { Text("Last Period (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
            placeholder = { Text("e.g. 2024-01-15") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = cycleLen, onValueChange = { cycleLen = it }, label = { Text("Cycle Length (days)") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val start = lmp.ifEmpty { return@Button }
            val cl = cycleLen.toIntOrNull() ?: return@Button
            val ovulationDay = (cl - 14).coerceAtLeast(1)
            result = DateUtils.addDays(start, ovulationDay - 1)
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple500)) { Text("Calculate Ovulation") }
        result?.let { date ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Purple50)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ovulation Date", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(DateUtils.formatDisplay(date), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Purple500))
                    Spacer(modifier = Modifier.height(4.dp))
                    val fertileStart = DateUtils.addDays(date, -5)
                    val fertileEnd = DateUtils.addDays(date, 1)
                    Text("Fertile Window: ${DateUtils.formatDisplay(fertileStart)} - ${DateUtils.formatDisplay(fertileEnd)}",
                        style = MaterialTheme.typography.bodySmall, color = Gray500)
                }
            }
        }
    }
}

@Composable
private fun FertilityWindowCalc() {
    var lmp by remember { mutableStateOf("") }
    var cycleLen by remember { mutableStateOf("28") }
    var luteal by remember { mutableStateOf("14") }
    var result by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = lmp, onValueChange = { lmp = it }, label = { Text("Last Period (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            placeholder = { Text("e.g. 2024-01-15") })
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = cycleLen, onValueChange = { cycleLen = it }, label = { Text("Cycle") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = luteal, onValueChange = { luteal = it }, label = { Text("Luteal") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val start = lmp.ifEmpty { return@Button }
            val cl = cycleLen.toIntOrNull() ?: return@Button
            val ll = luteal.toIntOrNull() ?: return@Button
            val follicular = cl - ll
            val ov = DateUtils.addDays(start, follicular - 1)
            result = Pair(DateUtils.addDays(ov, -5), DateUtils.addDays(ov, 1))
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Pink400)) { Text("Calculate Fertile Window") }
        result?.let { (start, end) ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Pink50)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fertile Window", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${DateUtils.formatDisplay(start)} - ${DateUtils.formatDisplay(end)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Pink500))
                    val today = DateUtils.today()
                    if (today >= start && today <= end) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(shape = RoundedCornerShape(8.dp), color = Green100) {
                            Text("You are in your fertile window!", modifier = Modifier.padding(8.dp), color = Green700,
                                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CycleLengthAnalyzer() {
    var inputDates by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text("Enter your last 6 period start dates (one per line, YYYY-MM-DD):",
            style = MaterialTheme.typography.bodyMedium, color = Gray600)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = inputDates, onValueChange = { inputDates = it },
            modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(12.dp),
            placeholder = { Text("2024-01-15\n2024-02-12\n2024-03-11\n...") })
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val dates = inputDates.lines().map { it.trim() }.filter { it.length == 10 }
            if (dates.size < 2) return@Button
            val gaps = dates.zipWithNext { a, b -> DateUtils.daysBetween(a, b) }.filter { it in 20..45 }
            val avg = if (gaps.isNotEmpty()) gaps.average() else 0.0
            val min = gaps.minOrNull() ?: 0; val max = gaps.maxOrNull() ?: 0
            val variation = if (gaps.isNotEmpty()) gaps.map { kotlin.math.abs(it - avg) }.average() else 0.0
            result = """
Average: ${"%.1f".format(avg)} days
Shortest: $min days | Longest: $max days
Variation: ${"%.1f".format(variation)} days
${if (variation > 5) "⚠ Your cycle is irregular" else "✓ Your cycle is regular"}
${gaps.size} cycle(s) analyzed
            """.trimIndent()
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue400)) { Text("Analyze Cycles") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Blue50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ============ PREGNANCY CALCULATORS ============

@Composable
private fun DueDateCalc() {
    var lmp by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text("Calculate due date from Last Menstrual Period:", style = MaterialTheme.typography.bodyMedium, color = Gray600)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = lmp, onValueChange = { lmp = it }, label = { Text("LMP Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            placeholder = { Text("e.g. 2024-01-15") })
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val date = lmp.ifEmpty { return@Button }
            val due = DateUtils.addDays(date, 280)
            val conception = DateUtils.addDays(date, 14)
            result = "Due Date: ${DateUtils.formatDisplay(due)}\nConception: ${DateUtils.formatDisplay(conception)}\nWeeks: 40"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Pink500)) { Text("Calculate Due Date") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Pink50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ConceptionDateCalc() {
    var dueDate by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            placeholder = { Text("e.g. 2024-12-25") })
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val dd = dueDate.ifEmpty { return@Button }
            val conception = DateUtils.addDays(dd, -266)
            val lmp = DateUtils.addDays(dd, -280)
            result = "Conception: ${DateUtils.formatDisplay(conception)}\nLMP: ${DateUtils.formatDisplay(lmp)}"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple400)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Purple50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun WeightGainCalc() {
    var preWeight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = preWeight, onValueChange = { preWeight = it }, label = { Text("Pre-pregnancy Weight (kg)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val pw = preWeight.toFloatOrNull() ?: return@Button
            val h = height.toFloatOrNull() ?: return@Button
            val bmi = pw / ((h / 100) * (h / 100))
            val range = when {
                bmi < 18.5f -> "12.5 - 18 kg"
                bmi < 25f -> "11.5 - 16 kg"
                bmi < 30f -> "7 - 11.5 kg"
                else -> "5 - 9 kg"
            }
            result = "BMI: ${"%.1f".format(bmi)}\nRecommended gain: $range"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal500)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Teal50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun GestationalAgeCalc() {
    var lmp by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = lmp, onValueChange = { lmp = it }, label = { Text("LMP Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            placeholder = { Text("e.g. 2024-01-15") })
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val date = lmp.ifEmpty { return@Button }
            val days = DateUtils.daysBetween(date, DateUtils.today())
            val weeks = days / 7; val rem = days % 7
            val trimester = when { weeks <= 12 -> 1; weeks <= 27 -> 2; else -> 3 }
            val dueDate = DateUtils.addDays(date, 280)
            result = "Gestational Age: $weeks weeks, $rem days\nTrimester: $trimester\nDue Date: ${DateUtils.formatDisplay(dueDate)}"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple600)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Purple50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ============ HEALTH CALCULATORS ============

@Composable
private fun BMICalc() {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val w = weight.toFloatOrNull() ?: return@Button
            val h = height.toFloatOrNull() ?: return@Button
            val bmi = w / ((h / 100) * (h / 100))
            val cat = when { bmi < 18.5f -> "Underweight"; bmi < 25f -> "Normal"; bmi < 30f -> "Overweight"; else -> "Obese" }
            result = "BMI: ${"%.1f".format(bmi)}\nCategory: $cat"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue500)) { Text("Calculate BMI") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Blue50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun BMRCalc() {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var isFemale by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age (years)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Female", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = isFemale, onCheckedChange = { isFemale = it })
            Text("Male", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val w = weight.toFloatOrNull() ?: return@Button
            val h = height.toFloatOrNull() ?: return@Button
            val a = age.toIntOrNull() ?: return@Button
            val bmr = if (isFemale) 655.1f + (9.563f * w) + (1.85f * h) - (4.676f * a)
            else 66.47f + (13.75f * w) + (5.003f * h) - (6.755f * a)
            result = "BMR: ${bmr.roundToInt()} calories/day"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange500)) { Text("Calculate BMR") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Orange50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CalorieCalc() {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var activity by remember { mutableIntStateOf(1) }
    var result by remember { mutableStateOf<String?>(null) }
    val activities = listOf("Sedentary", "Light", "Moderate", "Active", "Very Active")
    val multipliers = listOf(1.2f, 1.375f, 1.55f, 1.725f, 1.9f)

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") },
                modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Activity Level", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            activities.forEachIndexed { i, label ->
                FilterChip(selected = activity == i, onClick = { activity = i }, label = { Text(label, fontSize = 11.sp) })
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val w = weight.toFloatOrNull() ?: return@Button
            val h = height.toFloatOrNull() ?: return@Button
            val a = age.toIntOrNull() ?: return@Button
            val bmr = 655.1f + (9.563f * w) + (1.85f * h) - (4.676f * a)
            val tdee = bmr * multipliers[activity]
            result = "Daily Calories: ${tdee.roundToInt()} cal\nBMR: ${bmr.roundToInt()} cal\nActivity: ${activities[activity]}"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green500)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Green50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun WaterIntakeCalc() {
    var weight by remember { mutableStateOf("") }
    var exercise by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = exercise, onValueChange = { exercise = it },
            label = { Text("Daily Exercise (minutes)") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val w = weight.toFloatOrNull() ?: return@Button
            val ex = exercise.toIntOrNull() ?: 0
            val base = w * 0.033f
            val extra = ex * 0.012f
            val total = base + extra
            result = "Daily Water: ${"%.1f".format(total)} L (${"%.0f".format(total * 4.227)} cups)"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue400)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Blue50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SleepCalc() {
    var age by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age (years)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val a = age.toIntOrNull() ?: return@Button
            val hours = when { a <= 2 -> "11-14"; a <= 5 -> "10-13"; a <= 13 -> "9-11"; a <= 17 -> "8-10"; a <= 64 -> "7-9"; else -> "7-8" }
            result = "Recommended sleep: $hours hours"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple400)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Purple50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun IronIntakeCalc() {
    var age by remember { mutableStateOf("") }
    var pregnant by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age (years)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = pregnant, onCheckedChange = { pregnant = it })
            Text("Pregnant / Trying to conceive")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val a = age.toIntOrNull() ?: return@Button
            val iron = when { pregnant -> 27; a <= 8 -> 10; a <= 13 -> 8; a <= 18 -> 15; a <= 50 -> 18; else -> 8 }
            result = "Daily Iron: $iron mg\n${if (pregnant) "Pregnancy increases iron needs" else "Pair with Vitamin C for absorption"}"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Rose400)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Rose50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun MacroCalc() {
    var weight by remember { mutableStateOf("") }
    var goal by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<String?>(null) }
    val goals = listOf("Maintain", "Lose Weight", "Gain Muscle")

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Goal", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            goals.forEachIndexed { i, label ->
                FilterChip(selected = goal == i, onClick = { goal = i }, label = { Text(label) })
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            val w = weight.toFloatOrNull() ?: return@Button
            val protein = (w * when (goal) { 0 -> 1.2f; 1 -> 1.6f; else -> 1.8f }).roundToInt()
            val fat = (w * 0.8f).roundToInt()
            val carbs = (w * 3f).roundToInt()
            result = "Protein: ${protein}g\nFat: ${fat}g\nCarbs: ${carbs}g"
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal500)) { Text("Calculate") }
        result?.let { r ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Teal50)) {
                Text(r, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun GenericCalculatorTool(tool: HealthTool) {
    Box(modifier = Modifier.padding(20.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text("Coming soon!", style = MaterialTheme.typography.bodyLarge, color = Gray400)
    }
}

// ============ TIMER ============

@Composable
private fun TimerToolContent(tool: HealthTool) {
    var seconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var laps by remember { mutableStateOf<List<Int>>(emptyList()) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L); seconds++
        }
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val mins = seconds / 60; val secs = seconds % 60
        Text("%02d:%02d".format(mins, secs), style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold, color = tool.color))
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { isRunning = !isRunning }, shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tool.color)) {
                Icon(if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp)); Text(if (isRunning) "Pause" else "Start")
            }
            if (tool.id == 13) { // Contraction Timer
                OutlinedButton(onClick = { if (seconds > 0) laps = laps + seconds },
                    shape = RoundedCornerShape(16.dp)) { Text("Mark Contraction") }
            }
            OutlinedButton(onClick = { seconds = 0; laps = emptyList(); isRunning = false },
                shape = RoundedCornerShape(16.dp)) { Text("Reset") }
        }
        if (laps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Contractions (${laps.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    laps.takeLast(5).forEachIndexed { i, lap ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("#${laps.size - laps.takeLast(5).size + i + 1}: ${lap / 60}m ${lap % 60}s",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// ============ COUNTER ============

@Composable
private fun CounterToolContent(tool: HealthTool) {
    var count by remember { mutableIntStateOf(0) }
    var lastReset by remember { mutableStateOf(DateUtils.today()) }
    val sessionKey = "${tool.id}_$lastReset"

    Column(modifier = Modifier.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(sessionKey, style = MaterialTheme.typography.bodySmall, color = Gray400)
        Spacer(modifier = Modifier.height(8.dp))
        Text("$count", style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold, color = tool.color))
        Text(if (tool.id == 14) "Kicks Today" else "Count", style = MaterialTheme.typography.bodyMedium, color = Gray500)
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledTonalButton(onClick = { if (count > 0) count-- }, shape = CircleShape, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Filled.Remove, "Decrease")
            }
            Button(onClick = { count++ }, shape = CircleShape, modifier = Modifier.size(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tool.color)) {
                Icon(Icons.Filled.Add, "Increase", modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = { count = 0; lastReset = DateUtils.today() }, shape = RoundedCornerShape(12.dp)) { Text("Reset") }
        if (tool.id == 14 && count >= 10) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Green100) {
                Text("You've reached 10 kicks!", modifier = Modifier.padding(12.dp), color = Green700, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ============ CHECKLIST ============

@Composable
private fun ChecklistToolContent(tool: HealthTool) {
    val items = when (tool.id) {
        30 -> listOf("Drink 8 glasses of water", "15 min walk", "Eat a balanced meal", "Take vitamins", "Stretch for 10 min",
            "Practice gratitude", "Disconnect from screens 30min", "Get 7-8 hours sleep")
        34 -> listOf("Abdominal cramps", "Mood swings", "Fatigue", "Bloating", "Headache", "Breast tenderness",
            "Food cravings", "Back pain", "Insomnia", "Nausea")
        else -> listOf("Item 1", "Item 2", "Item 3")
    }
    var checked by remember { mutableStateOf(items.map { false }.toMutableList()) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        val done = checked.count { it }
        Text("$done / ${items.size} completed", style = MaterialTheme.typography.bodyMedium, color = Gray500)
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(progress = { done.toFloat() / items.size }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = tool.color, trackColor = Gray200)
        Spacer(modifier = Modifier.height(12.dp))
        items.forEachIndexed { i, item ->
            Row(modifier = Modifier.fillMaxWidth().clickable { checked = checked.toMutableList().also { it[i] = !it[i] } },
                verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked[i], onCheckedChange = { checked = checked.toMutableList().also { it[i] = it } })
                Spacer(modifier = Modifier.width(8.dp))
                Text(item, style = MaterialTheme.typography.bodyMedium,
                    color = if (checked[i]) Gray400 else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

// ============ QUIZ ============

@Composable
private fun QuizToolContent(tool: HealthTool) {
    val qa = when (tool.id) {
        7 -> listOf(
            Triple("Is your cycle between 21-35 days?", listOf("Yes, usually", "Sometimes", "No, often outside"), 0),
            Triple("Does your period length vary by 2+ days?", listOf("No, consistent", "Sometimes", "Yes, varies a lot"), 1),
            Triple("Do you skip periods often?", listOf("Never", "Occasionally", "Frequently"), 2),
        )
        8 -> listOf(
            Triple("What is the average menstrual cycle length?", listOf("21 days", "28 days", "35 days"), 1),
            Triple("When does ovulation typically occur?", listOf("Day 1", "Day 14", "Day 28"), 1),
            Triple("How long can sperm survive in fertile cervical mucus?", listOf("6-12 hours", "2-3 days", "5 days"), 2),
        )
        24 -> listOf(
            Triple("How often do you feel overwhelmed?", listOf("Rarely", "Sometimes", "Often"), 2),
            Triple("Do you have trouble sleeping due to worry?", listOf("No", "Sometimes", "Yes"), 2),
            Triple("How is your energy level lately?", listOf("Good", "Moderate", "Low"), 2),
        )
        31 -> listOf(
            Triple("Do you have irregular periods?", listOf("No", "Sometimes", "Yes"), 2),
            Triple("Do you experience excess facial/body hair?", listOf("No", "A little", "Yes"), 2),
            Triple("Do you have difficulty losing weight?", listOf("No", "Somewhat", "Yes"), 2),
        )
        32 -> listOf(
            Triple("Do you have painful periods?", listOf("No", "Moderate", "Severe"), 2),
            Triple("Do you have pain during intercourse?", listOf("No", "Sometimes", "Yes"), 2),
            Triple("Do you experience heavy bleeding?", listOf("No", "Moderate", "Yes, very heavy"), 2),
        )
        33 -> listOf(
            Triple("Are your periods becoming irregular?", listOf("No change", "Somewhat", "Yes"), 2),
            Triple("Do you experience hot flashes?", listOf("No", "Sometimes", "Frequently"), 2),
            Triple("Do you have vaginal dryness?", listOf("No", "Sometimes", "Yes"), 2),
        )
        else -> emptyList()
    }

    var answers by remember { mutableStateOf(qa.map { -1 }.toMutableList()) }
    var showResult by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        qa.forEachIndexed { qi, (question, options, _) ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${qi + 1}. $question", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    Spacer(modifier = Modifier.height(6.dp))
                    options.forEachIndexed { oi, opt ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { answers[qi] = oi; showResult = false },
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = answers[qi] == oi, onClick = { answers[qi] = oi; showResult = false })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(opt, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (answers.none { it == -1 } && qa.isNotEmpty()) {
            Button(onClick = { showResult = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tool.color)) { Text("See Results") }
        }

        if (showResult && qa.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            val totalScore = answers.mapIndexed { i, a -> if (a == qa[i].third) 2 else if (a >= 0) 1 else 0 }.sum()
            val maxScore = qa.size * 2
            val pct = totalScore.toFloat() / maxScore

            val (verdict, color) = when {
                tool.id == 7 -> if (totalScore <= 1) "Your cycle appears regular" to Green500
                else "You may have some irregularity. Consider consulting a doctor." to Orange400
                tool.id == 8 -> if (pct > 0.6f) "Great knowledge!" to Green500
                else "You could learn more about your cycle." to Blue400
                tool.id == 24 -> if (totalScore <= 2) "Low stress levels" to Green500
                else if (totalScore <= 4) "Moderate stress" to Orange400
                else "High stress - consider relaxation techniques" to Rose500
                tool.id == 31 -> if (totalScore <= 2) "Low likelihood of PCOS" to Green500
                else if (totalScore <= 4) "Some PCOS indicators" to Orange400
                else "Please consult a gynecologist for PCOS screening" to Rose500
                tool.id == 32 -> if (totalScore <= 2) "Low endometriosis indicators" to Green500
                else if (totalScore <= 4) "Some indicators present" to Orange400
                else "Please consult a specialist for endometriosis evaluation" to Rose500
                tool.id == 33 -> if (totalScore <= 2) "Unlikely perimenopause" to Green500
                else if (totalScore <= 4) "Possible perimenopause signs" to Orange400
                else "Please consult your doctor about menopause management" to Rose500
                else -> "Score: $totalScore/$maxScore" to Gray500
            }

            Surface(shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.1f)) {
                Text(verdict, modifier = Modifier.padding(16.dp), color = color, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ============ INFO ============

@Composable
private fun InfoToolContent(tool: HealthTool) {
    val content = when (tool.id) {
        12 -> "Baby Size Comparison:\n\nWeek 4: Poppy seed\nWeek 8: Raspberry\nWeek 12: Plum\nWeek 16: Avocado\nWeek 20: Banana\nWeek 24: Corn\nWeek 28: Eggplant\nWeek 32: Squash\nWeek 36: Pineapple\nWeek 40: Watermelon"
        29 -> "Daily Affirmations:\n\n\u2022 My body is strong and capable\n\u2022 I honor my natural rhythms\n\u2022 Every phase of my cycle has purpose\n\u2022 I listen to my body's wisdom\n\u2022 My health is my priority\n\u2022 I deserve rest and self-care\n\u2022 My cycle is a sign of vitality\n\u2022 I am in tune with my body\n\u2022 Each month brings renewal\n\u2022 I trust my body's intelligence"
        35 -> "Cervical Mucus Guide:\n\nAfter Period: Dry or sticky\nPre-Ovulation: Creamy, like lotion\nFertile: Clear, stretchy like egg whites\nMost Fertile: Maximum stretch, slippery\nPost-Ovulation: Thick, sticky again\n\nChecking cervical mucus is a key fertility awareness method."
        else -> "Information coming soon.\n\nCheck back for updates!"
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = tool.color.copy(alpha = 0.08f))) {
            Text(content, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ============ GUIDE ============

@Composable
private fun GuideToolContent(tool: HealthTool) {
    val content = when (tool.id) {
        5 -> "PMS Relief Guide:\n\n1. Exercise regularly - 30min walking or yoga\n2. Reduce salt to minimize bloating\n3. Stay hydrated - drink 8+ glasses of water\n4. Eat complex carbs for serotonin\n5. Get 7-8 hours of sleep\n6. Try calcium-rich foods\n7. Limit caffeine and alcohol\n8. Use heat therapy for cramps\n9. Practice stress management\n10. Track symptoms to identify patterns"
        6 -> "Period Pain Relief:\n\n1. Apply heat (heating pad/hot water bottle)\n2. Gentle stretching and yoga\n3. Over-the-counter pain relief\n4. Magnesium-rich foods\n5. Warm baths with Epsom salts\n6. Acupressure for lower back\n7. Stay active with light walking\n8. Avoid smoking and alcohol\n9. Try ginger or chamomile tea\n10. Rest when needed"
        11 -> "Pregnancy Week Guide:\n\nFirst Trimester (Weeks 1-12):\n- Major organ development\n- Morning sickness common\n- Extreme fatigue\n- Breast tenderness\n\nSecond Trimester (Weeks 13-27):\n- Baby's movements felt\n- Energy returns\n- Baby's hearing develops\n- Gender may be visible\n\nThird Trimester (Weeks 28-40):\n- Baby gains weight rapidly\n- Braxton Hicks contractions\n- Baby positions for birth\n- Full term at 37 weeks"
        26 -> "Yoga by Cycle Phase:\n\nMenstrual Phase (Days 1-5):\nRestorative poses, child's pose, forward folds\n\nFollicular Phase (Days 6-14):\nEnergetic flow, standing poses, heart openers\n\nOvulatory Phase (Days 15-17):\nBalance poses, hip openers, gentle flow\n\nLuteal Phase (Days 18-28):\nSlow flow, supported poses, twists\n\nAlways listen to your body and modify as needed."
        27 -> "Exercise by Cycle Phase:\n\nMenstrual: Light walking, stretching, yoga\nFollicular: High intensity, strength training\nOvulatory: Cardio, dance, team sports\nLuteal: Moderate exercise, Pilates, swimming\n\nStay hydrated and adjust intensity based on energy levels."
        36 -> "Cycle Phase Guide:\n\n1. MENSTRUAL (Days 1-5):\nUterus sheds lining. Rest, hydrate, iron-rich foods.\n\n2. FOLLICULAR (Days 6-14):\nEnergy rises. Great for new projects, exercise.\n\n3. OVULATORY (Days 15-17):\nPeak fertility. Best communication days.\n\n4. LUTEAL (Days 18-28):\nProgesterone rises. Focus inward, self-care."
        37 -> "Fertility Awareness:\n\nFAM methods help track fertile days:\n1. Calendar method - track cycle lengths\n2. Cervical mucus - observe changes\n3. Basal body temperature - daily temp tracking\n4. Combined approach - most effective\n\nBenefits: Natural, no hormones, body awareness\nSuccess rate: 76-88% with correct use"
        38 -> "Contraception Guide:\n\nHormonal Methods:\n- Pill (99% effective)\n- Patch (99%)\n- Ring (99%)\n- IUD hormonal (99%)\n\nNon-Hormonal:\n- Copper IUD (99%)\n- Condoms (98%)\n- Diaphragm (88%)\n- FAM (76-88%)\n\nEmergency: Morning-after pill (89-95%)\n\nDiscuss options with your healthcare provider."
        39 -> "Supplement Guide:\n\nMenstrual Phase:\nIron, Vitamin C, B vitamins\n\nFollicular Phase:\nFolic acid, B vitamins, Magnesium\n\nOvulatory Phase:\nVitamin D, Zinc, Antioxidants\n\nLuteal Phase:\nMagnesium, Vitamin B6, Calcium\n\nAlways consult a doctor before starting supplements."
        40 -> "Nutrition by Phase:\n\nMenstrual: Iron-rich foods (spinach, legumes), warm meals\nFollicular: Light proteins, fresh vegetables, fermented foods\nOvulatory: Anti-inflammatory foods, leafy greens, berries\nLuteal: Complex carbs, dark chocolate, nuts, seeds"
        41 -> "Sleep & Hormones:\n\nPoor sleep can disrupt:\n- Menstrual cycle regularity\n- Ovulation timing\n- Hormone production\n- Mood and energy\n\nTips for better sleep:\n- Consistent bedtime routine\n- Reduce blue light before bed\n- Cool room temperature\n- Magnesium or chamomile tea\n- Limit caffeine after 2pm"
        42 -> "Exercise in Pregnancy:\n\nSafe exercises:\n- Walking (30min daily)\n- Swimming\n- Prenatal yoga\n- Stationary cycling\n- Light strength training\n\nAvoid:\n- High impact activities\n- Lying flat on back (after 1st tri)\n- Contact sports\n- Heavy lifting\n- Hot yoga\n\nAlways consult your provider before starting."
        else -> "Guide content coming soon."
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = tool.color.copy(alpha = 0.06f))) {
            Text(content, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ============ JOURNAL ============

@Composable
private fun JournalToolContent(tool: HealthTool) {
    var entry by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val prompts = listOf(
        "How am I feeling today?",
        "What energy level am I experiencing?",
        "What's one thing I'm grateful for?",
        "How did my body feel today?",
        "What self-care did I practice?"
    )
    var promptIndex by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Surface(shape = RoundedCornerShape(12.dp), color = Pink100) {
            Text(prompts[promptIndex], modifier = Modifier.padding(12.dp), color = Pink700, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = entry, onValueChange = { entry = it; saved = false },
            modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(12.dp),
            placeholder = { Text("Write your thoughts...") })
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { promptIndex = (promptIndex + 1) % prompts.size },
                shape = RoundedCornerShape(12.dp)) { Text("New Prompt") }
            Button(onClick = { saved = true }, shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Pink400)) {
                Icon(Icons.Filled.Save, contentDescription = null); Spacer(modifier = Modifier.width(4.dp)); Text("Save Entry")
            }
        }
        if (saved) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Entry saved!", color = Green500, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun <T> MutableList<T>.toMutableList(): MutableList<T> = ArrayList(this)

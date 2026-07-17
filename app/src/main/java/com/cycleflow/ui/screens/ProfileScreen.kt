package com.cycleflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.cycleflow.data.model.*
import com.cycleflow.notification.ReminderWorker
import com.cycleflow.ui.components.AdLabel
import com.cycleflow.ui.components.BannerAdView
import com.cycleflow.ui.components.CycleFlowTopBar
import com.cycleflow.ui.theme.*
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: CycleViewModel
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    var showPregnancyDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp)
    ) {
        CycleFlowTopBar(title = "Profile")

        Spacer(modifier = Modifier.height(8.dp))

        // App Mode Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "App Mode",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))

                AppMode.entries.forEach { mode ->
                    val isSelected = profile?.appMode == mode
                    val icon = when (mode) {
                        AppMode.TRACKING -> Icons.Filled.CalendarMonth
                        AppMode.PREGNANCY -> Icons.Filled.Favorite
                        AppMode.TRYING_TO_CONCEIVE -> Icons.Filled.Eco
                    }
                    val desc = when (mode) {
                        AppMode.TRACKING -> "Track your cycle, fertility, and health"
                        AppMode.PREGNANCY -> "Track pregnancy progress and milestones"
                        AppMode.TRYING_TO_CONCEIVE -> "Optimize fertility tracking"
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        onClick = {
                            viewModel.setAppMode(mode)
                            if (mode == AppMode.PREGNANCY) {
                                showPregnancyDialog = true
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else Gray500,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.name.replace("_", " ")
                                        .replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold
                                        else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                        alpha = 0.7f
                                    ) else Gray500
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Cycle Settings
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Cycle Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))

                var cycleLen by remember(profile) {
                    mutableStateOf(profile?.cycleLength?.toString() ?: "28")
                }
                var periodLen by remember(profile) {
                    mutableStateOf(profile?.periodLength?.toString() ?: "5")
                }
                var lutealLen by remember(profile) {
                    mutableStateOf(profile?.lutealPhaseLength?.toString() ?: "14")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = cycleLen,
                        onValueChange = { cycleLen = it },
                        label = { Text("Cycle (days)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = periodLen,
                        onValueChange = { periodLen = it },
                        label = { Text("Period (days)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lutealLen,
                        onValueChange = { lutealLen = it },
                        label = { Text("Luteal (days)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val cl = cycleLen.toIntOrNull() ?: 28
                        val pl = periodLen.toIntOrNull() ?: 5
                        val ll = lutealLen.toIntOrNull() ?: 14
                        viewModel.updateCycleSettings(cl, pl, ll)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Update Settings")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Pregnancy Mode Settings
        if (profile?.appMode == AppMode.PREGNANCY) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Pink50)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pregnancy Settings",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Pink700
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    var dueDate by remember(profile) {
                        mutableStateOf(profile?.pregnancyDueDate ?: "")
                    }
                    var startDate by remember(profile) {
                        mutableStateOf(profile?.pregnancyStartDate ?: "")
                    }

                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("e.g., 2024-12-25") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("e.g., 2024-03-20") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.setPregnancyDates(dueDate, startDate)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Pink500)
                    ) {
                        Text("Save Pregnancy Info")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Security Settings
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Purple500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Security", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(8.dp))

                val isPinEnabled = profile?.pinEnabled == true

                // PIN Toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    onClick = {
                        if (isPinEnabled) {
                            viewModel.showPinSetup(PinMode.DISABLE)
                        } else {
                            viewModel.showPinSetup(PinMode.SET)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isPinEnabled) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = null,
                            tint = if (isPinEnabled) Green500 else Gray500,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isPinEnabled) "App Lock is ON" else "App Lock is OFF",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                if (isPinEnabled) "PIN protects your data" else "Protect your data with a PIN",
                                style = MaterialTheme.typography.bodySmall,
                                color = Gray500
                            )
                        }
                        Icon(
                            if (isPinEnabled) Icons.Filled.CheckCircle else Icons.Outlined.AddCircle,
                            contentDescription = null,
                            tint = if (isPinEnabled) Green500 else Gray400,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                if (isPinEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        onClick = { viewModel.showPinSetup(PinMode.CHANGE) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = Blue400, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Change PIN", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        onClick = { viewModel.showConfirm("Reset PIN?", "This will disable PIN protection. You can set a new PIN afterwards.") {
                            viewModel.resetPin()
                        }}
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.LockReset, contentDescription = null, tint = Orange400, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Reset PIN", style = MaterialTheme.typography.bodyLarge, color = Orange400)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Notification & Sound Settings
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = Blue500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notifications & Sound", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(12.dp))

                var notifEnabled by remember(profile) {
                    mutableStateOf(profile?.notificationEnabled ?: true)
                }
                var soundEnabled by remember(profile) {
                    mutableStateOf(profile?.soundEnabled ?: true)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notifications", style = MaterialTheme.typography.bodyLarge)
                        Text("Daily reminders & predictions", style = MaterialTheme.typography.bodySmall, color = Gray500)
                    }
                    Switch(
                        checked = notifEnabled,
                        onCheckedChange = {
                            notifEnabled = it
                            profile?.let { p ->
                                viewModel.updateProfile(p.copy(notificationEnabled = it))
                            }
                            if (it) ReminderWorker.scheduleDailyReminders(context)
                            else ReminderWorker.cancelAllReminders(context)
                        }
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notification Sound", style = MaterialTheme.typography.bodyLarge)
                        Text("Play sound with notifications", style = MaterialTheme.typography.bodySmall, color = Gray500)
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            viewModel.toggleSound(it)
                        }
                    )
                }

                if (notifEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Daily Reminder Time: ${profile?.reminderTime ?: "09:00"}",
                        style = MaterialTheme.typography.bodySmall, color = Gray500)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Danger Zone
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Data Management",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset All Data")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // About
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Cycle Flow v1.0",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray600
                )
                Text(
                    text = "Your complete menstrual health companion",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AdLabel()
        BannerAdView()

        Spacer(modifier = Modifier.height(8.dp))
    }

    // Reset Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data?") },
            text = { Text("This will permanently delete all your cycle data, logs, and settings. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Pregnancy Setup Dialog
    if (showPregnancyDialog) {
        var dueDate by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPregnancyDialog = false },
            title = { Text("Set Pregnancy Dates") },
            text = {
                Column {
                    Text(
                        text = "Enter your due date to start tracking:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("e.g., 2024-12-25") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dueDate.length == 10) {
                            viewModel.setPregnancyDates(dueDate, DateUtils.today())
                            showPregnancyDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPregnancyDialog = false }) {
                    Text("Skip")
                }
            }
        )
    }
}

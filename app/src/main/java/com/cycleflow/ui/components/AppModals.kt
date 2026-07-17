package com.cycleflow.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cycleflow.data.model.Badge
import com.cycleflow.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AlertModal(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    message: String,
    confirmText: String = "OK",
    onConfirm: () -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = { onDismiss?.invoke() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = iconTint.copy(alpha = 0.12f), modifier = Modifier.size(64.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = Gray500, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = iconTint)) {
                    Text(confirmText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ConfirmModal(
    title: String,
    message: String,
    confirmText: String = "Confirm",
    cancelText: String = "Cancel",
    confirmColor: Color = MaterialTheme.colorScheme.primary,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = Gray500, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)) { Text(cancelText) }
                    Button(onClick = onConfirm, modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = confirmColor)) {
                        Text(confirmText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackModal(
    type: FeedbackType,
    title: String,
    message: String,
    autoDismissMs: Long = 2000,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(autoDismissMs)
        visible = false
        delay(300)
        onDismiss()
    }

    AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            val (icon, color) = when (type) {
                FeedbackType.SUCCESS -> Icons.Filled.CheckCircle to Green500
                FeedbackType.ERROR -> Icons.Filled.Error to Rose500
                FeedbackType.WARNING -> Icons.Filled.Warning to Orange400
                FeedbackType.INFO -> Icons.Filled.Info to Blue400
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(message, style = MaterialTheme.typography.bodySmall, color = Gray500, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

enum class FeedbackType { SUCCESS, ERROR, WARNING, INFO }

@Composable
fun AchievementModal(
    badge: Badge,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableStateOf(0f) }
    var rotation by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        scale = 1f
        rotation = 360f
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Achievement Unlocked!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Orange400))
                Spacer(modifier = Modifier.height(16.dp))
                Surface(shape = CircleShape, color = Orange400.copy(alpha = 0.12f), modifier = Modifier.size(80.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Orange400, modifier = Modifier.size(40.dp))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(badge.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Text(badge.description, style = MaterialTheme.typography.bodyMedium, color = Gray500, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange400)) {
                    Text("Awesome!", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StreakModal(
    streak: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = Orange400.copy(alpha = 0.12f), modifier = Modifier.size(80.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Orange400, modifier = Modifier.size(40.dp))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("$streak-Day Streak!", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, color = Orange400))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Keep up the great work! You're building a healthy tracking habit.",
                    style = MaterialTheme.typography.bodyMedium, color = Gray500, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (streak == 7 || streak == 30 || streak == 90 || streak % 50 == 0) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Orange100) {
                            Text("Milestone!", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = Orange700, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange400)) {
                    Text("Keep Going!", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PinEntryModal(
    title: String = "Enter PIN",
    subtitle: String = "",
    onPinEntered: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    val maxLength = 4

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Gray500)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(maxLength) { i ->
                        Box(
                            modifier = Modifier.size(16.dp).clip(CircleShape)
                                .background(if (i < pin.length) MaterialTheme.colorScheme.primary else Gray200)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                // Number pad
                val keys = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    keys.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { key ->
                                Box(
                                    modifier = Modifier.size(72.dp, 56.dp).clip(CircleShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            when {
                                                key == "⌫" && pin.isNotEmpty() -> pin = pin.dropLast(1)
                                                key == "⌫" -> {}
                                                key.isNotEmpty() && pin.length < maxLength -> pin += key
                                            }
                                            if (pin.length == maxLength) {
                                                onPinEntered(pin)
                                            }
                                        }
                                        .background(
                                            if (key.isEmpty()) Color.Transparent
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key.isNotEmpty()) {
                                        Text(key, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    }
}

@Composable
fun SecurityModal(
    title: String,
    message: String,
    securityIcon: ImageVector = Icons.Filled.Lock,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = Purple500.copy(alpha = 0.12f), modifier = Modifier.size(64.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(securityIcon, contentDescription = null, tint = Purple500, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = Gray500, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple500)) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LevelUpModal(
    level: Int,
    title: String,
    points: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Level Up!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Purple500))
                Spacer(modifier = Modifier.height(16.dp))
                Surface(shape = CircleShape, color = Purple500.copy(alpha = 0.12f), modifier = Modifier.size(80.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$level", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, color = Purple500))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Level $level: $title", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Purple500))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$points total points", style = MaterialTheme.typography.bodyMedium, color = Gray500)
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple500)) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

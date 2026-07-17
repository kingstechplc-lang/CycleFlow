package com.cycleflow.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cycleflow.ui.theme.*

@Composable
fun PinSetupScreen(
    mode: PinMode,
    currentPin: String = "",
    onPinSet: (String) -> Unit,
    onPinVerified: (String) -> Unit,
    onBack: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var shake by remember { mutableStateOf(0f) }

    val maxLength = 4

    val title = when (mode) {
        PinMode.SET -> if (step == 0) "Set Your PIN" else "Confirm PIN"
        PinMode.VERIFY -> "Enter PIN"
        PinMode.CHANGE -> "Enter Current PIN"
        PinMode.DISABLE -> "Enter PIN to Disable"
    }
    val subtitle = when (mode) {
        PinMode.SET -> if (step == 0) "Choose a 4-digit PIN to secure your data" else "Re-enter your PIN to confirm"
        PinMode.VERIFY -> "Enter your 4-digit PIN to continue"
        PinMode.CHANGE -> "Verify your identity"
        PinMode.DISABLE -> "Enter your PIN to disable security"
    }

    fun handleDigit(digit: String) {
        if (error.isNotEmpty()) error = ""

        when (mode) {
            PinMode.SET -> {
                if (step == 0 && pin.length < maxLength) {
                    pin += digit
                    if (pin.length == maxLength) {
                        step = 1
                    }
                } else if (step == 1 && confirmPin.length < maxLength) {
                    confirmPin += digit
                    if (confirmPin.length == maxLength) {
                        if (pin == confirmPin) {
                            onPinSet(pin)
                        } else {
                            error = "PINs don't match. Try again."
                            pin = ""; confirmPin = ""; step = 0
                        }
                    }
                }
            }
            PinMode.VERIFY, PinMode.CHANGE, PinMode.DISABLE -> {
                if (pin.length < maxLength) {
                    pin += digit
                    if (pin.length == maxLength) {
                        onPinVerified(pin)
                    }
                }
            }
        }
    }

    fun handleDelete() {
        when (mode) {
            PinMode.SET -> {
                if (step == 1 && confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                else if (step == 0) pin = pin.dropLast(1)
                else { step = 0; pin = ""; confirmPin = "" }
            }
            else -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp).padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (mode != PinMode.VERIFY) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") }
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(shape = CircleShape, color = Purple500.copy(alpha = 0.12f), modifier = Modifier.size(64.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = Purple500, modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Gray500, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(20.dp))

        // PIN dots
        val currentDisplay = when (mode) {
            PinMode.SET -> if (step == 0) pin else confirmPin
            else -> pin
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(maxLength) { i ->
                Box(modifier = Modifier.size(16.dp).clip(CircleShape)
                    .background(if (i < currentDisplay.length) Purple500 else Gray200))
            }
        }

        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = Rose500, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Number pad
        val keys = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier.size(76.dp, 60.dp).clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    when {
                                        key == "⌫" -> handleDelete()
                                        key.isNotEmpty() -> handleDigit(key)
                                    }
                                }
                                .background(
                                    when {
                                        key.isEmpty() -> Color.Transparent
                                        key == "⌫" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "⌫") {
                                Icon(Icons.Filled.Backspace, contentDescription = "Delete", tint = Gray600,
                                    modifier = Modifier.size(24.dp))
                            } else if (key.isNotEmpty()) {
                                Text(key, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium))
                            }
                        }
                    }
                }
            }
        }

        if (mode == PinMode.VERIFY) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onDismiss) {
                Text("Use biometric or cancel", color = Gray500)
            }
        }
    }
}

enum class PinMode { SET, VERIFY, CHANGE, DISABLE }

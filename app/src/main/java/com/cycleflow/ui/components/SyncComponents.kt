package com.cycleflow.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cycleflow.data.repository.SyncSummary
import com.cycleflow.ui.theme.*
import kotlinx.coroutines.delay

enum class SyncBannerState { HIDDEN, ONLINE, OFFLINE, SYNCING, SYNCED, ERROR }

@Composable
fun SyncStatusBanner(
    isOnline: Boolean,
    isSyncing: Boolean,
    pendingCount: Int,
    lastSyncResult: SyncSummary?,
    onSyncTap: () -> Unit,
    onInfoTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = when {
        isSyncing -> SyncBannerState.SYNCING
        !isOnline -> SyncBannerState.OFFLINE
        pendingCount == 0 && lastSyncResult == null -> SyncBannerState.ONLINE
        pendingCount == 0 && lastSyncResult != null -> SyncBannerState.SYNCED
        else -> SyncBannerState.ERROR
    }

    val bgColor = when (state) {
        SyncBannerState.ONLINE -> Green500.copy(alpha = 0.12f)
        SyncBannerState.OFFLINE -> Orange400.copy(alpha = 0.12f)
        SyncBannerState.SYNCING -> Blue400.copy(alpha = 0.12f)
        SyncBannerState.SYNCED -> Green500.copy(alpha = 0.12f)
        SyncBannerState.ERROR -> Rose500.copy(alpha = 0.12f)
        SyncBannerState.HIDDEN -> Color.Transparent
    }

    val textColor = when (state) {
        SyncBannerState.ONLINE -> Green700
        SyncBannerState.OFFLINE -> Orange700
        SyncBannerState.SYNCING -> Blue700
        SyncBannerState.SYNCED -> Green700
        SyncBannerState.ERROR -> Rose700
        SyncBannerState.HIDDEN -> Color.Transparent
    }

    val icon = when (state) {
        SyncBannerState.ONLINE -> Icons.Filled.Cloud
        SyncBannerState.OFFLINE -> Icons.Filled.CloudOff
        SyncBannerState.SYNCING -> Icons.Filled.Sync
        SyncBannerState.SYNCED -> Icons.Filled.CloudDone
        SyncBannerState.ERROR -> Icons.Filled.CloudOff
        SyncBannerState.HIDDEN -> Icons.Filled.Cloud
    }

    val label = when (state) {
        SyncBannerState.ONLINE -> "Connected"
        SyncBannerState.OFFLINE -> "You're offline — changes saved locally"
        SyncBannerState.SYNCING -> "Syncing your data..."
        SyncBannerState.SYNCED -> "All data synced"
        SyncBannerState.ERROR -> "$pendingCount items waiting to sync"
        SyncBannerState.HIDDEN -> ""
    }

    AnimatedVisibility(
        visible = state != SyncBannerState.HIDDEN,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = bgColor,
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )
                if (state == SyncBannerState.ERROR || state == SyncBannerState.OFFLINE) {
                    TextButton(
                        onClick = onSyncTap,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("Sync", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = textColor)
                    }
                }
                IconButton(
                    onClick = onInfoTap,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun SyncInfoModal(
    isOnline: Boolean,
    isSyncing: Boolean,
    pendingCount: Int,
    lastSyncResult: SyncSummary?,
    onDismiss: () -> Unit,
    onSyncNow: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header icon
                Surface(
                    shape = CircleShape,
                    color = Pink500.copy(alpha = 0.1f),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.CloudSync,
                            contentDescription = null,
                            tint = Pink500,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Offline-First Sync",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Gray50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatusRow(
                            icon = if (isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            iconTint = if (isOnline) Green500 else Orange400,
                            label = "Connection",
                            value = if (isOnline) "Online" else "Offline"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusRow(
                            icon = Icons.Filled.Storage,
                            iconTint = Blue400,
                            label = "Local Database",
                            value = "Always available"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusRow(
                            icon = if (isSyncing) Icons.Filled.Sync else Icons.Filled.CloudDone,
                            iconTint = if (isSyncing) Blue400 else Green500,
                            label = "Server Sync",
                            value = when {
                                isSyncing -> "Syncing..."
                                pendingCount == 0 -> "All up to date"
                                else -> "$pendingCount pending items"
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Info items
                InfoFeature(
                    icon = Icons.Filled.OfflineBolt,
                    iconTint = Green500,
                    title = "Works Offline",
                    description = "All your logs save instantly to your device — even without internet."
                )
                Spacer(modifier = Modifier.height(10.dp))
                InfoFeature(
                    icon = Icons.Filled.Sync,
                    iconTint = Blue500,
                    title = "Auto-Syncs Online",
                    description = "When connected, your data syncs to the cloud automatically in the background."
                )
                Spacer(modifier = Modifier.height(10.dp))
                InfoFeature(
                    icon = Icons.Filled.Shield,
                    iconTint = Purple500,
                    title = "Never Lose Data",
                    description = "Offline entries are queued and synced when you reconnect. Your data is always safe."
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Sync now button
                Button(
                    onClick = onSyncNow,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Pink500),
                    enabled = isOnline && !isSyncing && pendingCount > 0
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isSyncing) "Syncing..." else if (pendingCount > 0) "Sync $pendingCount Items"
                        else "All Synced",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (pendingCount > 0 && !isOnline) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Connect to the internet to sync",
                        style = MaterialTheme.typography.bodySmall,
                        color = Orange400,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onDismiss) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Gray500)
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
        }
    }
}

@Composable
private fun InfoFeature(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = iconTint.copy(alpha = 0.1f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            Text(description, style = MaterialTheme.typography.bodySmall, color = Gray500)
        }
    }
}

package com.cycleflow.ui.components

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
import androidx.compose.ui.unit.dp
import com.cycleflow.data.model.AppNotification
import com.cycleflow.data.model.NotificationType
import com.cycleflow.ui.theme.*
import com.cycleflow.viewmodel.CycleViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationCenter(
    viewModel: CycleViewModel,
    onDismiss: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()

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
            Text("Notifications", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f))
            if (unreadCount > 0) {
                TextButton(onClick = { viewModel.markAllNotifsRead() }) { Text("Mark all read") }
            }
            IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.NotificationsNone, contentDescription = null, modifier = Modifier.size(48.dp), tint = Gray300)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No notifications yet", style = MaterialTheme.typography.bodyLarge, color = Gray400)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                items(notifications) { notif ->
                    NotificationItem(notif, onClick = { viewModel.markNotifRead(notif.id) })
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(notification: AppNotification, onClick: () -> Unit) {
    val (icon, color) = when (notification.type) {
        NotificationType.STREAK -> Icons.Filled.LocalFireDepartment to Orange400
        NotificationType.BADGE -> Icons.Filled.EmojiEvents to Orange400
        NotificationType.LEVEL_UP -> Icons.Filled.TrendingUp to Purple500
        NotificationType.PREDICTION -> Icons.Filled.CalendarMonth to Rose500
        NotificationType.REMINDER -> Icons.Filled.NotificationsActive to Blue400
        NotificationType.TIP -> Icons.Filled.Lightbulb to Teal500
        NotificationType.ACHIEVEMENT -> Icons.Filled.Star to Orange400
        NotificationType.SYSTEM -> Icons.Filled.Info to Gray500
    }

    val timeStr = remember(notification.timestamp) {
        val sdf = SimpleDateFormat("MMM dd 'at' HH:mm", Locale.US)
        sdf.format(Date(notification.timestamp))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (!notification.isRead) color.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(notification.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f))
                    if (!notification.isRead) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(notification.message, style = MaterialTheme.typography.bodySmall, color = Gray500)
                Spacer(modifier = Modifier.height(4.dp))
                Text(timeStr, style = MaterialTheme.typography.labelSmall, color = Gray400)
            }
        }
    }
    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Gray100)
}

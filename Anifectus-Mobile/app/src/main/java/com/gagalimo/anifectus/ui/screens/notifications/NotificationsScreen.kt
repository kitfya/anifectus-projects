package com.gagalimo.anifectus.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.NotificationDto
import com.gagalimo.anifectus.data.repository.NotificationRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen(
    notificationRepository: NotificationRepository,
    onNavigateBack: () -> Unit
) {
    var notifications by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadNotifications() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = notificationRepository.getNotifications()
            isLoading = false
            result.fold(
                onSuccess = { notifications = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat notifikasi" }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadNotifications()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Notifikasi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (notifications.any { !it.isRead }) {
                        IconButton(onClick = {
                            scope.launch {
                                notificationRepository.markAllAsRead()
                                notifications = notifications.map { it.copy(isRead = true) }
                            }
                        }) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Tandai Semua Dibaca", tint = PrimaryColor)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadNotifications() },
                modifier = Modifier.padding(innerPadding)
            )
            notifications.isEmpty() -> EmptyStateView(
                title = "Belum Ada Notifikasi",
                message = "Anda akan menerima pemberitahuan otomatis saat status verifikasi atau alur adopsi diperbarui.",
                icon = Icons.Default.Notifications,
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        NotificationItem(
                            notification = item,
                            onClick = {
                                if (!item.isRead) {
                                    scope.launch {
                                        notificationRepository.markAsRead(item.id)
                                        notifications = notifications.map {
                                            if (it.id == item.id) it.copy(isRead = true) else it
                                        }
                                    }
                                }
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: NotificationDto,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (notification.isRead) MaterialTheme.colorScheme.surface else PrimaryColor.copy(alpha = 0.05f))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (notification.isRead) Color.LightGray.copy(alpha = 0.3f) else PrimaryColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = if (notification.isRead) Color.Gray else PrimaryColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                fontWeight = if (notification.isRead) FontWeight.SemiBold else FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = notification.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.sentAt?.take(16) ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}

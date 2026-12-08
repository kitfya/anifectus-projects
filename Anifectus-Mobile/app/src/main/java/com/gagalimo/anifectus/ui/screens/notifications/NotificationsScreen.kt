package com.gagalimo.anifectus.ui.screens.notifications

import androidx.compose.foundation.BorderStroke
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
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen(
    notificationRepository: NotificationRepository,
    onNavigateBack: () -> Unit,
    onOpenAdoption: (Int) -> Unit,
    onOpenAnimal: (Int) -> Unit,
    onOpenForum: () -> Unit,
    onOpenForumThread: (Int) -> Unit,
    onOpenProfile: () -> Unit
) {
    var notifications by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf(1) }
    var lastPage by remember { mutableStateOf(1) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadNotifications(page: Int = 1, showLoading: Boolean = true) {
        if (showLoading) isLoading = true else isLoadingMore = true
        errorMessage = null
        scope.launch {
            val result = notificationRepository.getNotifications(page)
            isLoading = false
            isLoadingMore = false
            result.fold(
                onSuccess = { response ->
                    currentPage = response.meta?.currentPage ?: page
                    lastPage = response.meta?.lastPage ?: page
                    notifications = if (page == 1) response.data else notifications + response.data
                },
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
                subtitle = "Pembaruan adopsi dan akunmu",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (notifications.any { !it.isRead }) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    scope.launch {
                                        notificationRepository.markAllAsRead()
                                        notifications = notifications.map { it.copy(isRead = true) }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = "Tandai Semua Dibaca",
                                tint = PrimaryColor,
                                modifier = Modifier.size(19.dp)
                            )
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
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                when (item.referenceType) {
                                    "adoption_application" -> item.referenceId?.let(onOpenAdoption)
                                    "animal" -> item.referenceId?.let(onOpenAnimal)
                                    "chat_message" -> onOpenForum()
                                    "forum_thread" -> item.referenceId?.let(onOpenForumThread)
                                    "user_verification" -> onOpenProfile()
                                }
                            }
                        )
                    }
                    if (currentPage < lastPage) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                } else {
                                    OutlinedButton(onClick = { loadNotifications(currentPage + 1, showLoading = false) }) {
                                        Text("Muat Notifikasi Lainnya")
                                    }
                                }
                            }
                        }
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (notification.isRead) MaterialTheme.colorScheme.surface else SoftCream,
        border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (notification.isRead) BorderSoft.copy(alpha = 0.5f) else Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = if (notification.isRead) TextTertiary else PrimaryColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title,
                    fontWeight = if (notification.isRead) FontWeight.SemiBold else FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = notification.sentAt?.take(16) ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = TextTertiary
                )
            }

            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PrimaryColor)
                )
            }
        }
    }
}

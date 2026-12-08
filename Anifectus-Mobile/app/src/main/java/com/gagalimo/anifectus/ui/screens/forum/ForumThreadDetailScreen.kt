package com.gagalimo.anifectus.ui.screens.forum

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.ForumCommentDto
import com.gagalimo.anifectus.data.model.ForumThreadDto
import com.gagalimo.anifectus.data.repository.ForumRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumThreadDetailScreen(
    threadId: Int,
    forumRepository: ForumRepository,
    onNavigateBack: () -> Unit
) {
    var thread by remember { mutableStateOf<ForumThreadDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var commentText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun load(showLoading: Boolean = true) {
        if (showLoading) isLoading = true
        errorMessage = null
        scope.launch {
            val result = forumRepository.getThread(threadId)
            isLoading = false
            result.fold(
                onSuccess = { thread = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat diskusi" }
            )
        }
    }

    LaunchedEffect(threadId) {
        load()
    }

    fun sendComment() {
        val text = commentText.trim()
        if (text.isEmpty() || isSending) return
        isSending = true
        sendError = null
        scope.launch {
            val result = forumRepository.addComment(threadId, text)
            isSending = false
            result.fold(
                onSuccess = {
                    commentText = ""
                    load(showLoading = false)
                },
                onFailure = { sendError = it.message ?: "Gagal mengirim balasan" }
            )
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Diskusi",
                subtitle = thread?.title,
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        bottomBar = {
            if (thread != null) {
                Surface(shadowElevation = 8.dp) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        if (!sendError.isNullOrBlank()) {
                            Text(
                                text = sendError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = commentText,
                                onValueChange = {
                                    commentText = it
                                    sendError = null
                                },
                                placeholder = { Text("Tulis balasan...") },
                                maxLines = 3,
                                shape = RoundedCornerShape(20.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { sendComment() }),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledIconButton(
                                onClick = { sendComment() },
                                enabled = commentText.isNotBlank() && !isSending
                            ) {
                                if (isSending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim")
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { load() },
                modifier = Modifier.padding(innerPadding)
            )
            thread == null -> LoadingView(modifier = Modifier.padding(innerPadding))
            else -> {
                val currentThread = thread!!
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryBadge(label = currentThread.categoryLabel)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = currentThread.createdAt?.take(10) ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = currentThread.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AuthorAvatar(name = currentThread.author?.name ?: "Anonim")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = currentThread.author?.name ?: "Anonim",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (currentThread.animal != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Terkait hewan: ${currentThread.animal.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryColor
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = currentThread.body,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = PrimaryColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${currentThread.comments.size} Balasan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (currentThread.comments.isEmpty()) {
                        item {
                            Text(
                                text = "Belum ada balasan. Mulai diskusi dengan komentar pertama.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(currentThread.comments, key = { it.id }) { comment ->
                            ForumCommentItem(comment = comment)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ForumCommentItem(comment: ForumCommentDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AuthorAvatar(name = comment.author?.name ?: "Anonim")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = comment.author?.name ?: "Anonim",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = comment.createdAt?.take(10) ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = comment.body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

package com.gagalimo.anifectus.ui.screens.forum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.ForumThreadDto
import com.gagalimo.anifectus.data.repository.ForumRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.EmptyStateView
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val forumCategories = listOf(
    null to "Semua",
    "umum" to "Umum",
    "adopsi" to "Adopsi",
    "kesehatan" to "Kesehatan",
    "tips" to "Tips",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumScreen(
    forumRepository: ForumRepository,
    onNavigateToThread: (Int) -> Unit,
    onCreateThread: () -> Unit
) {
    var threads by remember { mutableStateOf<List<ForumThreadDto>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun load(reset: Boolean, showLoading: Boolean = true) {
        if (showLoading) isLoading = true
        errorMessage = null
        scope.launch {
            val targetPage = if (reset) 1 else page + 1
            val result = forumRepository.getThreads(
                query = search.ifBlank { null },
                category = category,
                page = targetPage
            )
            isLoading = false
            result.fold(
                onSuccess = {
                    threads = if (reset) it.data else threads + it.data
                    page = targetPage
                    hasMore = targetPage < (it.meta?.lastPage ?: 1)
                },
                onFailure = { errorMessage = it.message ?: "Gagal memuat forum" }
            )
        }
    }

    LaunchedEffect(search, category) {
        delay(350)
        load(reset = true)
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Forum",
                subtitle = "Diskusi komunitas pecinta anabul"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateThread,
                containerColor = PrimaryColor,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Buat Diskusi") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = {
                    Text(
                        "Cari diskusi...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = PrimaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = PrimaryColor,
                    unfocusedBorderColor = BorderSoft
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .height(52.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                forumCategories.forEach { (value, label) ->
                    AnifectusChip(
                        text = label,
                        selected = category == value,
                        onClick = { category = value }
                    )
                }
            }

            when {
                isLoading && threads.isEmpty() -> LoadingView()
                errorMessage != null && threads.isEmpty() -> ErrorView(
                    message = errorMessage!!,
                    onRetry = { load(reset = true) }
                )
                threads.isEmpty() -> EmptyStateView(
                    title = "Forum Masih Sepi",
                    message = "Jadilah yang pertama membuka diskusi untuk komunitas pecinta hewan.",
                    icon = Icons.AutoMirrored.Filled.Chat
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(threads, key = { it.id }) { thread ->
                            ForumThreadCard(thread = thread, onClick = { onNavigateToThread(thread.id) })
                        }

                        if (hasMore) {
                            item {
                                TextButton(
                                    onClick = { load(reset = false, showLoading = false) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Muat diskusi lainnya")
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
private fun ForumThreadCard(thread: ForumThreadDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(label = thread.categoryLabel)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = thread.createdAt?.take(10) ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = thread.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = thread.preview,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            if (thread.animal != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Terkait: ${thread.animal.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                AuthorAvatar(name = thread.author?.name ?: "Anonim")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = thread.author?.name ?: "Anonim",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${thread.commentsCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(label: String) {
    Surface(
        color = PrimaryColor.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AuthorAvatar(name: String) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(PrimaryColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryColor
        )
    }
}

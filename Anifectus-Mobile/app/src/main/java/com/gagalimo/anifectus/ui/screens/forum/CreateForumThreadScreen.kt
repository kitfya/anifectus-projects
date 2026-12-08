package com.gagalimo.anifectus.ui.screens.forum

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.CreateForumThreadRequest
import com.gagalimo.anifectus.data.repository.ForumRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.StatusDangerLight
import kotlinx.coroutines.launch

private val threadCategories = listOf(
    "umum" to "Umum",
    "adopsi" to "Adopsi",
    "kesehatan" to "Kesehatan",
    "tips" to "Tips",
)

@Composable
fun CreateForumThreadScreen(
    forumRepository: ForumRepository,
    animalId: Int? = null,
    onCreated: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("umum") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Buat Diskusi",
                subtitle = "Bagikan cerita atau pertanyaanmu",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (animalId != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Diskusi ini akan ditautkan ke hewan yang sedang Anda lihat.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = StatusDangerLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            CustomTextField(
                value = title,
                onValueChange = { title = it },
                label = "Judul Diskusi *",
                placeholder = "Contoh: Tips merawat kucing adopsi"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Kategori", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                threadCategories.forEach { (value, label) ->
                    AnifectusChip(
                        text = label,
                        selected = category == value,
                        onClick = { category = value }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = body,
                onValueChange = { body = it },
                label = "Isi Diskusi *",
                placeholder = "Tulis pertanyaan, pengalaman, atau tips Anda...",
                singleLine = false,
                maxLines = 8
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Publikasikan Diskusi",
                isLoading = isSubmitting,
                onClick = {
                    if (title.isBlank() || body.isBlank()) {
                        errorMessage = "Judul dan isi diskusi wajib diisi."
                        return@PrimaryButton
                    }
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        val result = forumRepository.createThread(
                            CreateForumThreadRequest(
                                title = title.trim(),
                                body = body.trim(),
                                category = category,
                                animalId = animalId
                            )
                        )
                        isSubmitting = false
                        result.fold(
                            onSuccess = { onCreated(it.id) },
                            onFailure = { errorMessage = it.message ?: "Gagal membuat diskusi" }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

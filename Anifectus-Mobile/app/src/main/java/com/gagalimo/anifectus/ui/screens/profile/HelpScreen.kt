package com.gagalimo.anifectus.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.AboutDto
import com.gagalimo.anifectus.data.model.FaqDto
import com.gagalimo.anifectus.data.repository.AboutRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    aboutRepository: AboutRepository,
    onNavigateBack: () -> Unit
) {
    var about by remember { mutableStateOf<AboutDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadAbout() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = aboutRepository.getAbout()
            isLoading = false
            result.fold(
                onSuccess = { about = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat panduan" }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadAbout()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Bantuan & Panduan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadAbout() },
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                val data = about
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item {
                        Text(
                            "Pertanyaan yang Sering Diajukan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(data?.faq ?: emptyList()) { faq ->
                        FaqCard(faq)
                    }

                    data?.contact?.let { contact ->
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Hubungi Kami",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    contact["email"]?.let { email ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Email, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(email, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    contact["website"]?.let { website ->
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Language, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(website, style = MaterialTheme.typography.bodyMedium)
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
}

@Composable
private fun FaqCard(faq: FaqDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = faq.question,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = faq.answer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

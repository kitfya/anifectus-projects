package com.gagalimo.anifectus.ui.screens.adoption

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AdoptionApplicationDto
import com.gagalimo.anifectus.data.repository.AdoptionRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun AdoptionListScreen(
    adoptionRepository: AdoptionRepository,
    authRepository: AuthRepository,
    onNavigateToDetail: (Int) -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val isPetOwner = currentUser?.role == "pet_owner"

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = incoming (for owner) or my (for adopter)
    var applications by remember { mutableStateOf<List<AdoptionApplicationDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadApplications() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val typeParam = if (isPetOwner) {
                if (selectedTab == 0) "incoming" else "outgoing"
            } else {
                "outgoing"
            }

            val result = adoptionRepository.getApplications(type = typeParam)
            isLoading = false
            result.fold(
                onSuccess = { applications = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat daftar adopsi" }
            )
        }
    }

    LaunchedEffect(selectedTab, isPetOwner) {
        loadApplications()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Pengajuan Adopsi",
                subtitle = "Pantau status pengajuan adopsi"
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isPetOwner) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnifectusChip(
                        text = "Pengajuan Masuk",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    AnifectusChip(
                        text = "Pengajuan Saya",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when {
                isLoading -> LoadingView(modifier = Modifier.weight(1f))
                errorMessage != null -> ErrorView(
                    message = errorMessage!!,
                    onRetry = { loadApplications() },
                    modifier = Modifier.weight(1f)
                )
                applications.isEmpty() -> {
                    EmptyStateView(
                        title = "Belum Ada Pengajuan",
                        message = if (isPetOwner && selectedTab == 0) {
                            "Belum ada calon adopter yang mengajukan adopsi untuk hewan Anda."
                        } else {
                            "Anda belum memiliki riwayat pengajuan adopsi hewan."
                        },
                        icon = Icons.Default.Assignment,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 8.dp, )
                    ) {
                        items(applications, key = { it.id }) { item ->
                            AdoptionApplicationCard(
                                application = item,
                                onClick = { onNavigateToDetail(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdoptionApplicationCard(
    application: AdoptionApplicationDto,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0xFF292524).copy(alpha = 0.06f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = application.animal?.primaryPhotoUrl,
                contentDescription = application.animal?.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = application.animal?.name ?: "Hewan Adopsi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(status = application.ownerDecisionStatus)
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Pemohon: ${application.adopter?.name ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = application.statusDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

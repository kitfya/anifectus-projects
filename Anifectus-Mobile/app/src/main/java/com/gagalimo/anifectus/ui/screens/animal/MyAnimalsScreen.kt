package com.gagalimo.anifectus.ui.screens.animal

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.StatusDanger
import com.gagalimo.anifectus.ui.theme.StatusWarningDark
import com.gagalimo.anifectus.ui.theme.StatusWarningLight
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun MyAnimalsScreen(
    animalRepository: AnimalRepository,
    authRepository: AuthRepository,
    onNavigateToAddAnimal: () -> Unit,
    onNavigateToEditAnimal: (Int) -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var animalToDelete by remember { mutableStateOf<AnimalDto?>(null) }
    var statusFilter by remember { mutableStateOf("all") }

    val scope = rememberCoroutineScope()
    val currentUser by authRepository.currentUser.collectAsState(initial = null)

    fun loadMyAnimals() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = animalRepository.getMyAnimals()
            isLoading = false
            result.fold(
                onSuccess = { animals = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat hewan saya" }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadMyAnimals()
    }

    val filteredAnimals = when (statusFilter) {
        "available" -> animals.filter { it.adoptionStatus == "available" && it.moderationStatus == "approved" }
        "pending" -> animals.filter { it.moderationStatus == "pending" }
        "adopted" -> animals.filter { it.adoptionStatus == "adopted" }
        else -> animals
    }

    fun countFor(filter: String): Int = when (filter) {
        "available" -> animals.count { it.adoptionStatus == "available" && it.moderationStatus == "approved" }
        "pending" -> animals.count { it.moderationStatus == "pending" }
        "adopted" -> animals.count { it.adoptionStatus == "adopted" }
        else -> animals.size
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Anabul Saya",
                subtitle = "Kelola daftar anabul",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(PrimaryColor)
                            .clickable(onClick = onNavigateToAddAnimal)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tambah",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (currentUser != null && currentUser?.verificationStatus != "verified") {
                VerificationRequiredBanner(onClick = onNavigateToVerification)
            }

            when {
                isLoading -> LoadingView()
                errorMessage != null -> ErrorView(
                    message = errorMessage!!,
                    onRetry = { loadMyAnimals() }
                )
                animals.isEmpty() -> EmptyStateView(
                    title = "Belum Ada Anabul Terdaftar",
                    message = "Daftarkan anabul pertamamu dan bantu mereka menemukan keluarga baru.",
                    icon = Icons.Default.Pets,
                    actionButton = {
                        PrimaryButton(
                            text = "Daftarkan Anabul",
                            onClick = onNavigateToAddAnimal,
                            modifier = Modifier.width(220.dp)
                        )
                    }
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnifectusChip(
                                    text = "Semua (${countFor("all")})",
                                    selected = statusFilter == "all",
                                    onClick = { statusFilter = "all" }
                                )
                                AnifectusChip(
                                    text = "${countFor("available")} Aktif",
                                    selected = statusFilter == "available",
                                    onClick = { statusFilter = "available" }
                                )
                                AnifectusChip(
                                    text = "${countFor("pending")} Verifikasi",
                                    selected = statusFilter == "pending",
                                    onClick = { statusFilter = "pending" }
                                )
                                AnifectusChip(
                                    text = "${countFor("adopted")} Teradopsi",
                                    selected = statusFilter == "adopted",
                                    onClick = { statusFilter = "adopted" }
                                )
                            }
                        }

                        if (filteredAnimals.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Tidak Ada Anabul",
                                    message = "Belum ada anabul dengan status ini.",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                )
                            }
                        } else {
                            items(filteredAnimals, key = { it.id }) { animal ->
                                MyAnimalCard(
                                    animal = animal,
                                    onClick = { onNavigateToAnimalDetail(animal.id) },
                                    onEdit = { onNavigateToEditAnimal(animal.id) },
                                    onDelete = { animalToDelete = animal }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .clickable(onClick = onNavigateToAddAnimal)
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddCircle,
                                    contentDescription = null,
                                    tint = PrimaryColor,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = "Daftarkan Anabul Lainnya",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (animalToDelete != null) {
        AlertDialog(
            onDismissRequest = { animalToDelete = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = { Text("Hapus Anabul?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Apakah Anda yakin ingin menghapus data '${animalToDelete?.name}'? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = animalToDelete!!.id
                        animalToDelete = null
                        scope.launch {
                            animalRepository.deleteAnimal(id)
                            animals = animals.filter { it.id != id }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { animalToDelete = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MyAnimalCard(
    animal: AnimalDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0xFF292524).copy(alpha = 0.06f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.7f))
    ) {
        Column {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = animal.primaryPhotoUrl,
                    contentDescription = animal.name,
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = animal.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        StatusBadge(
                            status = if (animal.moderationStatus == "pending") "pending" else animal.adoptionStatus
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${animal.displaySpecies} • ${animal.displayGender} • ${animal.formattedAge}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = animal.locationCity.ifBlank { "Lokasi belum diatur" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TextTertiary
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderSoft.copy(alpha = 0.7f), thickness = 1.dp)

            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftCream)
                        .clickable(onClick = onEdit),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = PrimaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Edit Profil",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusDanger.copy(alpha = 0.08f))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Hapus",
                        tint = StatusDanger,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VerificationRequiredBanner(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(StatusWarningLight)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = StatusWarningDark,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Akun Belum Terverifikasi",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Verifikasi akun untuk mengunggah data anabul.",
                style = MaterialTheme.typography.bodySmall,
                color = StatusWarningDark
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = StatusWarningDark,
            modifier = Modifier.size(20.dp)
        )
    }
}

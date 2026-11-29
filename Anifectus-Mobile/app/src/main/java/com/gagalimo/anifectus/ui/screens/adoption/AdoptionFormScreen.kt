package com.gagalimo.anifectus.ui.screens.adoption

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AdoptionRepository
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.StatusWarning
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionFormScreen(
    animalId: Int,
    animalRepository: AnimalRepository,
    adoptionRepository: AdoptionRepository,
    authRepository: AuthRepository,
    onSuccessSubmit: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var animal by remember { mutableStateOf<AnimalDto?>(null) }
    var isLoadingAnimal by remember { mutableStateOf(true) }

    var reason by remember { mutableStateOf("") }
    var livingEnvironment by remember { mutableStateOf("") }
    var experienceLevel by remember { mutableStateOf("Pemula") }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var createdApplicationId by remember { mutableStateOf<Int?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(animalId) {
        val result = animalRepository.getAnimalDetail(animalId)
        isLoadingAnimal = false
        result.onSuccess { animal = it }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Formulir Adopsi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (isLoadingAnimal) {
            LoadingView(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Account verification warning if not verified
                if (currentUser?.verificationStatus != "approved") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusWarning.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusWarning)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Akun Anda berstatus '${currentUser?.verificationStatus ?: "pending"}'. Admin akan memverifikasi identitas Anda saat memproses pengajuan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Selected Animal Summary Card
                animal?.let { pet ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = pet.primaryPhotoUrl,
                                contentDescription = pet.name,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = pet.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(text = "${pet.displaySpecies} • ${pet.breed}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "Lokasi: ${pet.locationCity}", style = MaterialTheme.typography.labelSmall, color = PrimaryColor)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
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

                Text("Informasi Kesiapan Calon Adopter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(12.dp))

                CustomTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Alasan Mengadopsi Hewan Ini *",
                    placeholder = "Ceritakan mengapa Anda tertarik mengadopsi hewan ini...",
                    singleLine = false,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                CustomTextField(
                    value = livingEnvironment,
                    onValueChange = { livingEnvironment = it },
                    label = "Kondisi Lingkungan Tempat Tinggal *",
                    placeholder = "Contoh: Rumah dengan halaman berpagar, ada anggota keluarga lain yang menyukai hewan...",
                    singleLine = false,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tingkat Pengalaman Memelihara *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Pemula", "Menengah", "Berpengalaman").forEach { level ->
                        FilterChip(
                            selected = experienceLevel == level,
                            onClick = { experienceLevel = level },
                            label = { Text(level) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryColor,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Info notice
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pengajuan akan ditinjau oleh Admin dan diteruskan ke Pemilik Hewan untuk persetujuan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PrimaryButton(
                    text = "Kirim Pengajuan Adopsi",
                    isLoading = isSubmitting,
                    onClick = {
                        if (reason.isBlank() || livingEnvironment.isBlank()) {
                            errorMessage = "Harap lengkapi alasan dan kondisi lingkungan tempat tinggal Anda."
                            return@PrimaryButton
                        }
                        isSubmitting = true
                        errorMessage = null
                        scope.launch {
                            val result = adoptionRepository.submitApplication(
                                animalId = animalId,
                                reason = reason.trim(),
                                livingEnvironment = livingEnvironment.trim(),
                                experienceLevel = experienceLevel,
                                documentFile = null
                            )
                            isSubmitting = false
                            result.fold(
                                onSuccess = {
                                    createdApplicationId = it.id
                                    showSuccessDialog = true
                                },
                                onFailure = { errorMessage = it.message ?: "Gagal mengirimkan pengajuan" }
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(48.dp)) },
            title = { Text("Pengajuan Terkirim!") },
            text = { Text("Formulir pengajuan adopsi Anda berhasil dikirimkan. Anda dapat memantau status perkembangan verifikasi pada menu Riwayat Adopsi.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        createdApplicationId?.let { onSuccessSubmit(it) } ?: onNavigateBack()
                    }
                ) {
                    Text("Lihat Pengajuan")
                }
            }
        )
    }
}

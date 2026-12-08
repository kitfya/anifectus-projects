package com.gagalimo.anifectus.ui.screens.adoption

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AdoptionRepository
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.StatusWarningDark
import com.gagalimo.anifectus.ui.theme.StatusWarningLight
import com.gagalimo.anifectus.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.io.File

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
    var documentFile by remember { mutableStateOf<File?>(null) }
    var documentName by remember { mutableStateOf<String?>(null) }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var createdApplicationId by remember { mutableStateOf<Int?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val file = copyDocumentToCache(context, uri)
            when {
                file == null -> errorMessage = "Dokumen tidak dapat dibaca."
                file.length() > 5 * 1024 * 1024 -> errorMessage = "Ukuran dokumen melebihi 5 MB."
                else -> {
                    documentFile = file
                    documentName = queryDisplayName(context, uri) ?: file.name
                }
            }
        }
    }

    LaunchedEffect(animalId) {
        val result = animalRepository.getAnimalDetail(animalId)
        isLoadingAnimal = false
        result.onSuccess { animal = it }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Formulir Adopsi",
                subtitle = "Lengkapi data untuk mengajukan adopsi",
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
                if (currentUser?.verificationStatus != "verified") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(StatusWarningLight)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusWarningDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Akun Anda berstatus '${currentUser?.verificationStatus ?: "pending"}'. Admin akan memverifikasi identitas Anda saat memproses pengajuan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusWarningDark
                        )
                    }
                }

                // Selected Animal Summary Card
                animal?.let { pet ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, BorderSoft)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = pet.primaryPhotoUrl,
                                contentDescription = pet.name,
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = pet.name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${pet.displaySpecies} • ${pet.breed}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = PrimaryColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = pet.locationCity.ifBlank { "Lokasi belum diatur" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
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

                Text(
                    "Informasi Kesiapan Calon Adopter",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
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
                        AnifectusChip(
                            text = level,
                            selected = experienceLevel == level,
                            onClick = { experienceLevel = level }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Dokumen Pendukung (Opsional)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "KTP/KK atau dokumen pendukung lain berformat JPG, PNG, atau PDF maksimal 5 MB.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        documentPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BorderSoft),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (documentName == null) "Pilih Dokumen" else "Ganti Dokumen")
                }

                if (documentName != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = documentName!!,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            documentFile = null
                            documentName = null
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus dokumen")
                        }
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
                                documentFile = documentFile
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
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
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

private fun copyDocumentToCache(context: Context, uri: Uri): File? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        val file = File.createTempFile("adoption_doc", null, context.cacheDir)
        file.outputStream().use { output -> input.copyTo(output) }
        file
    }
}.getOrNull()

private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
}.getOrNull()

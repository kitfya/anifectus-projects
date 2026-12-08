package com.gagalimo.anifectus.ui.screens.adoption

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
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
import com.gagalimo.anifectus.data.model.AdoptionApplicationDto
import com.gagalimo.anifectus.data.repository.AdoptionRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.StatusDanger
import com.gagalimo.anifectus.ui.theme.StatusSuccess
import com.gagalimo.anifectus.ui.theme.StatusWarning
import com.gagalimo.anifectus.ui.theme.StatusWarningLight
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionDetailScreen(
    applicationId: Int,
    adoptionRepository: AdoptionRepository,
    authRepository: AuthRepository,
    onNavigateToForum: (Int?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var application by remember { mutableStateOf<AdoptionApplicationDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }

    // Dialog states
    var showDecisionDialog by remember { mutableStateOf(false) }
    var decisionType by remember { mutableStateOf("approved") }
    var decisionNotes by remember { mutableStateOf("") }
    var isProcessingDecision by remember { mutableStateOf(false) }

    var showVaccineUploadDialog by remember { mutableStateOf(false) }
    var vaccineDate by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var vaccineNotes by remember { mutableStateOf("") }
    var vaccinePhotoUri by remember { mutableStateOf<Uri?>(null) }
    var vaccinePhotoFile by remember { mutableStateOf<File?>(null) }
    val context = LocalContext.current
    val vaccinePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            vaccinePhotoUri = uri
            vaccinePhotoFile = runCatching {
                val file = File.createTempFile("vaccine_proof", ".jpg", context.cacheDir)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                file
            }.getOrNull()
        }
    }
    var vaccineCameraFile by remember { mutableStateOf<File?>(null) }
    val vaccineCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = vaccineCameraFile
        if (success && file != null) {
            vaccinePhotoFile = file
            vaccinePhotoUri = Uri.fromFile(file)
        }
    }
    var isUploadingVaccine by remember { mutableStateOf(false) }

    var isConfirmingVaccine by remember { mutableStateOf(false) }
    var isCompletingHandover by remember { mutableStateOf(false) }
    var isChangingHandover by remember { mutableStateOf(false) }
    var showRejectProofDialog by remember { mutableStateOf(false) }
    var rejectProofFeedback by remember { mutableStateOf("") }
    var isRejectingProof by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun loadDetail() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = adoptionRepository.getApplicationDetail(applicationId)
            isLoading = false
            result.fold(
                onSuccess = { application = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat detail" }
            )
        }
    }

    LaunchedEffect(applicationId) {
        loadDetail()
    }

    val isPetOwner = currentUser?.role == "pet_owner" || application?.animal?.owner?.id == currentUser?.id

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Detail Pengajuan",
                subtitle = "Pantau alur adopsi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadDetail() },
                modifier = Modifier.padding(innerPadding)
            )
            application != null -> {
                val app = application!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    if (!actionMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = actionMessage!!,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Animal & Participant Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = app.animal?.primaryPhotoUrl,
                                    contentDescription = app.animal?.name,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.animal?.name ?: "Hewan Adopsi",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${app.animal?.displaySpecies} • ${app.animal?.breed}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Status: ${app.statusDisplay}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryColor
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isPetOwner) "Calon Adopter" else "Pemilik Hewan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isPetOwner) app.adopter?.name ?: "-" else app.animal?.owner?.name ?: "-",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { onNavigateToForum(app.animalId) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Diskusi Forum")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Visual Progress Step Timeline
                    Text("Progres Tahapan Adopsi", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            TimelineStep(
                                title = "1. Pengajuan Terkirim",
                                description = "Calon adopter telah mengisi formulir adopsi",
                                isDone = true
                            )
                            TimelineStep(
                                title = "2. Verifikasi Admin",
                                description = if (app.adminVerificationStatus == "verified") "Berkas diverifikasi oleh admin" else "Menunggu validasi dokumen oleh Admin",
                                isDone = app.adminVerificationStatus == "verified"
                            )
                            TimelineStep(
                                title = "3. Keputusan Pemilik Hewan",
                                description = when (app.ownerDecisionStatus) {
                                    "approved" -> "Pengajuan disetujui oleh pemilik hewan"
                                    "rejected" -> "Pengajuan ditolak oleh pemilik hewan"
                                    else -> "Menunggu peninjauan pemilik hewan"
                                },
                                isDone = app.ownerDecisionStatus == "approved"
                            )
                            TimelineStep(
                                title = "4. Bukti Foto Vaksinasi (BR-06)",
                                description = if (app.vaccinationProofSubmittedAt != null) "Pemilik telah mengunggah bukti vaksin" else "Wajib diunggah sebelum serah terima fisik",
                                isDone = app.vaccinationProofSubmittedAt != null
                            )
                            TimelineStep(
                                title = "5. Konfirmasi Adopter (Siap Serah Terima)",
                                description = if (app.vaccinationProofConfirmedAt != null) "Bukti vaksinasi telah dikonfirmasi adopter" else "Menunggu konfirmasi foto bukti vaksin",
                                isDone = app.vaccinationProofConfirmedAt != null
                            )
                            TimelineStep(
                                title = "6. Serah Terima Hewan Selesai",
                                description = if (app.handoverStatus == "completed") "Proses adopsi hewan telah rampung" else "Serah terima fisik hewan",
                                isDone = app.handoverStatus == "completed",
                                isLast = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Application Details
                    Text("Detail Pengajuan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Alasan Mengadopsi:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = app.reasonForAdoption, style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Lingkungan Rumah:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = app.livingEnvironment, style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Pengalaman:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = app.experienceLevel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

                            if (!app.ownerNotes.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Catatan Pemilik:", style = MaterialTheme.typography.labelSmall, color = PrimaryColor)
                                Text(text = app.ownerNotes!!, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // Vaccination Proof Section (UC-16, BR-06)
                    if (app.vaccinationProofs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Dokumentasi Bukti Vaksinasi", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))

                        val proof = app.vaccinationProofs.first()
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                AsyncImage(
                                    model = proof.proofPhotoUrl,
                                    contentDescription = "Bukti Vaksin",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Tgl Vaksin: ${proof.vaccinationDate ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    StatusBadge(status = proof.adopterConfirmationStatus)
                                }
                                if (!proof.vaccineNotes.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Catatan: ${proof.vaccineNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Adopter action to confirm vaccine proof
                                if (!isPetOwner && proof.adopterConfirmationStatus == "pending") {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    PrimaryButton(
                                        text = "Konfirmasi Bukti Vaksinasi",
                                        isLoading = isConfirmingVaccine,
                                        onClick = {
                                            isConfirmingVaccine = true
                                            scope.launch {
                                                val res = adoptionRepository.confirmVaccinationProof(
                                                    proofId = proof.id,
                                                    status = "confirmed",
                                                    feedback = "Bukti vaksinasi telah sesuai"
                                                )
                                                isConfirmingVaccine = false
                                                res.fold(
                                                    onSuccess = {
                                                        actionMessage = "Bukti vaksinasi berhasil dikonfirmasi! Status kini Siap Serah Terima."
                                                        loadDetail()
                                                    },
                                                    onFailure = { errorMessage = it.message }
                                                )
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { showRejectProofDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger)
                                    ) {
                                        Text("Tolak Bukti Vaksinasi")
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // ACTION BUTTONS BASED ON ACTOR ROLE & STATUS
                    if (isPetOwner) {
                        // 1. Owner Decision (if admin verified & owner pending)
                        if (app.adminVerificationStatus == "verified" && app.ownerDecisionStatus == "pending") {
                            Text("Keputusan Pemilik Hewan (BR-01)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        decisionType = "approved"
                                        showDecisionDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Setujui")
                                }

                                Button(
                                    onClick = {
                                        decisionType = "rejected"
                                        showDecisionDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tolak")
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // 2. Upload Vaccine Proof (if owner approved & vaccine not uploaded)
                        if (app.ownerDecisionStatus == "approved" && app.vaccinationProofSubmittedAt == null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = StatusWarningLight),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Tahap Wajib: Unggah Bukti Vaksinasi (BR-06)",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PrimaryColor
                                    )
                                    Text(
                                        text = "Unggah foto buku/kartu vaksinasi hewan sebelum serah terima fisik dilakukan.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PrimaryButton(
                                        text = "Unggah Bukti Vaksin",
                                        onClick = { showVaccineUploadDialog = true }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // 3. Complete Handover (if vaccine confirmed & not yet completed)
                        if (app.vaccinationProofConfirmedAt != null && app.handoverStatus != "completed") {
                            PrimaryButton(
                                text = "Selesaikan Serah Terima Hewan",
                                isLoading = isCompletingHandover,
                                containerColor = StatusSuccess,
                                onClick = {
                                    isCompletingHandover = true
                                    scope.launch {
                                        val res = adoptionRepository.updateHandover(
                                            id = app.id,
                                            status = "completed",
                                            notes = "Serah terima fisik hewan telah dilaksanakan dengan baik."
                                        )
                                        isCompletingHandover = false
                                        res.fold(
                                            onSuccess = {
                                                actionMessage = "Proses adopsi hewan berhasil diselesaikan!"
                                                loadDetail()
                                            },
                                            onFailure = { errorMessage = it.message }
                                        )
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        isChangingHandover = true
                                        scope.launch {
                                            val res = adoptionRepository.updateHandover(
                                                id = app.id,
                                                status = "scheduled",
                                                notes = "Serah terima dijadwalkan."
                                            )
                                            isChangingHandover = false
                                            res.fold(
                                                onSuccess = {
                                                    actionMessage = "Serah terima berhasil dijadwalkan."
                                                    loadDetail()
                                                },
                                                onFailure = { errorMessage = it.message }
                                            )
                                        }
                                    },
                                    enabled = !isChangingHandover,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Jadwalkan")
                                }
                                OutlinedButton(
                                    onClick = {
                                        isChangingHandover = true
                                        scope.launch {
                                            val res = adoptionRepository.updateHandover(
                                                id = app.id,
                                                status = "cancelled",
                                                notes = "Serah terima dibatalkan."
                                            )
                                            isChangingHandover = false
                                            res.fold(
                                                onSuccess = {
                                                    actionMessage = "Serah terima dibatalkan."
                                                    loadDetail()
                                                },
                                                onFailure = { errorMessage = it.message }
                                            )
                                        }
                                    },
                                    enabled = !isChangingHandover,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger)
                                ) {
                                    Text("Batalkan")
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Owner Decision Dialog
    if (showDecisionDialog) {
        val isApprove = decisionType == "approved"
        AlertDialog(
            onDismissRequest = { showDecisionDialog = false },
            title = { Text(if (isApprove) "Setujui Permohonan Adopsi" else "Tolak Permohonan Adopsi") },
            text = {
                Column {
                    Text(
                        text = if (isApprove) "Apakah Anda yakin ingin menyetujui pengajuan adopsi ini? Anda selanjutnya wajib mengunggah bukti vaksinasi."
                        else "Berikan alasan penolakan untuk calon adopter.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = decisionNotes,
                        onValueChange = { decisionNotes = it },
                        label = { Text("Catatan Pemilik") },
                        placeholder = { Text("Opsional...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isProcessingDecision = true
                        scope.launch {
                            val res = adoptionRepository.decideApplication(
                                id = applicationId,
                                decision = decisionType,
                                ownerNotes = decisionNotes.ifBlank { null }
                            )
                            isProcessingDecision = false
                            showDecisionDialog = false
                            res.fold(
                                onSuccess = {
                                    actionMessage = if (isApprove) "Pengajuan disetujui! Silakan unggah bukti vaksinasi." else "Pengajuan telah ditolak."
                                    loadDetail()
                                },
                                onFailure = { errorMessage = it.message }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApprove) StatusSuccess else StatusDanger
                    )
                ) {
                    Text(if (isApprove) "Setujui" else "Tolak")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDecisionDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Upload Vaccine Proof Dialog
    if (showVaccineUploadDialog) {
        AlertDialog(
            onDismissRequest = { showVaccineUploadDialog = false },
            title = { Text("Unggah Bukti Foto Vaksinasi") },
            text = {
                Column {
                    Text("Masukkan tanggal vaksinasi dan catatan obat/vaksin yang telah diberikan:", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = vaccineDate,
                        onValueChange = { vaccineDate = it },
                        label = { Text("Tanggal Vaksinasi (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = vaccineNotes,
                        onValueChange = { vaccineNotes = it },
                        label = { Text("Catatan Vaksin (Rabies/Parvo dll)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                vaccinePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galeri")
                        }
                        OutlinedButton(
                            onClick = {
                                val file = File.createTempFile("vaccine_camera", ".jpg", context.cacheDir)
                                vaccineCameraFile = file
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                vaccineCamera.launch(uri)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kamera")
                        }
                    }
                    vaccinePhotoUri?.let { uri ->
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(
                            model = uri,
                            contentDescription = "Foto bukti vaksinasi",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val photo = vaccinePhotoFile
                        if (photo == null) {
                            errorMessage = "Pilih foto bukti vaksinasi terlebih dahulu."
                        } else {
                            isUploadingVaccine = true
                            scope.launch {
                                val res = adoptionRepository.uploadVaccinationProof(
                                    applicationId = applicationId,
                                    date = vaccineDate,
                                    notes = vaccineNotes,
                                    photoFile = photo
                                )
                                isUploadingVaccine = false
                                showVaccineUploadDialog = false
                                res.fold(
                                    onSuccess = {
                                        actionMessage = "Bukti vaksinasi berhasil diunggah! Menunggu konfirmasi dari adopter."
                                        loadDetail()
                                    },
                                    onFailure = { errorMessage = it.message }
                                )
                            }
                        }
                    }
                ) {
                    Text("Kirim Bukti")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVaccineUploadDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Reject Vaccine Proof Dialog
    if (showRejectProofDialog) {
        val proofId = application?.vaccinationProofs?.lastOrNull()?.id
        AlertDialog(
            onDismissRequest = { showRejectProofDialog = false },
            title = { Text("Tolak Bukti Vaksinasi") },
            text = {
                Column {
                    Text(
                        "Berikan alasan penolakan agar pemilik hewan dapat mengunggah ulang bukti vaksinasi.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rejectProofFeedback,
                        onValueChange = { rejectProofFeedback = it },
                        label = { Text("Alasan Penolakan") },
                        placeholder = { Text("Contoh: foto bukti tidak terbaca") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rejectProofFeedback.isBlank()) {
                            errorMessage = "Alasan penolakan wajib diisi."
                        } else if (proofId == null) {
                            errorMessage = "Bukti vaksinasi tidak ditemukan."
                        } else {
                            isRejectingProof = true
                            scope.launch {
                                val res = adoptionRepository.confirmVaccinationProof(
                                    proofId = proofId,
                                    status = "rejected",
                                    feedback = rejectProofFeedback.trim()
                                )
                                isRejectingProof = false
                                showRejectProofDialog = false
                                res.fold(
                                    onSuccess = {
                                        actionMessage = "Bukti vaksinasi ditolak. Pemilik hewan perlu mengunggah ulang."
                                        rejectProofFeedback = ""
                                        loadDetail()
                                    },
                                    onFailure = { errorMessage = it.message }
                                )
                            }
                        }
                    },
                    enabled = !isRejectingProof,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Tolak Bukti")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectProofDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun TimelineStep(
    title: String,
    description: String,
    isDone: Boolean,
    isLast: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isDone) StatusSuccess else Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.Check else Icons.Default.Circle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (isDone) StatusSuccess.copy(alpha = 0.5f) else Color.LightGray.copy(alpha = 0.5f))
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = if (!isLast) 12.dp else 0.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                color = if (isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

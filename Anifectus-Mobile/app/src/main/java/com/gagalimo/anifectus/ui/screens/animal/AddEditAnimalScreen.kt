package com.gagalimo.anifectus.ui.screens.animal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.StatusWarning
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAnimalScreen(
    animalRepository: AnimalRepository,
    authRepository: AuthRepository,
    animalId: Int? = null,
    onNavigateToVerification: () -> Unit,
    onSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val isEdit = animalId != null
    var isPrefilling by remember { mutableStateOf(isEdit) }
    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("dog") }
    var breed by remember { mutableStateOf("") }
    var ageMonths by remember { mutableStateOf("12") }
    var gender by remember { mutableStateOf("male") }
    var sizeCategory by remember { mutableStateOf("medium") }
    var activityLevel by remember { mutableStateOf("medium") }
    var healthStatus by remember { mutableStateOf("Sehat, aktif, tidak ada penyakit kronis") }
    var vaccinationStatus by remember { mutableStateOf(true) }
    var sterilizationStatus by remember { mutableStateOf(true) }
    var temperament by remember { mutableStateOf("Ramah, penurut, suka bermain") }
    var description by remember { mutableStateOf("") }
    var locationCity by remember { mutableStateOf("Bandar Lampung") }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    var photoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var photoFiles by remember { mutableStateOf<List<File>>(emptyList()) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val isVerified = currentUser?.verificationStatus == "verified"

    LaunchedEffect(animalId) {
        val id = animalId ?: return@LaunchedEffect
        animalRepository.getAnimalDetail(id).fold(
            onSuccess = { animal ->
                name = animal.name
                species = animal.species
                breed = animal.breed
                ageMonths = animal.ageMonths.toString()
                gender = animal.gender
                sizeCategory = animal.sizeCategory
                activityLevel = animal.activityLevel
                healthStatus = animal.healthStatus ?: ""
                vaccinationStatus = animal.vaccinationStatus
                sterilizationStatus = animal.sterilizationStatus
                temperament = animal.temperament ?: ""
                description = animal.description
                locationCity = animal.locationCity
            },
            onFailure = { errorMessage = it.message ?: "Gagal memuat data hewan" }
        )
        isPrefilling = false
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && photoFiles.size < 5) {
            val file = uriToJpeg(context, uri)
            when {
                file == null -> errorMessage = "Foto tidak dapat dibaca. Pilih file JPEG/PNG."
                file.length() > 5 * 1024 * 1024 -> errorMessage = "Ukuran foto melebihi 5 MB."
                else -> {
                    photoUris = photoUris + uri
                    photoFiles = photoFiles + file
                }
            }
        }
    }

    var cameraFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = cameraFile
        if (success && file != null && photoFiles.size < 5) {
            when {
                file.length() > 5 * 1024 * 1024 -> errorMessage = "Ukuran foto melebihi 5 MB."
                else -> {
                    photoUris = photoUris + Uri.fromFile(file)
                    photoFiles = photoFiles + file
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = if (isEdit) "Edit Data Anabul" else "Tambah Anabul",
                subtitle = if (isEdit) "Perbarui profil anabul" else "Daftarkan anabul untuk diadopsi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (isPrefilling) {
            LoadingView(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = com.gagalimo.anifectus.ui.theme.StatusDangerLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (currentUser != null && !isVerified) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(com.gagalimo.anifectus.ui.theme.StatusWarningLight)
                        .clickable(onClick = onNavigateToVerification)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = com.gagalimo.anifectus.ui.theme.StatusWarningDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Akun Belum Terverifikasi",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Verifikasi akun untuk mengunggah data anabul.",
                            style = MaterialTheme.typography.bodySmall,
                            color = com.gagalimo.anifectus.ui.theme.StatusWarningDark
                        )
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = com.gagalimo.anifectus.ui.theme.StatusWarningDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text("Identitas Anabul", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Hewan *",
                placeholder = "Contoh: Milo, Luna..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Jenis Spesies *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("dog" to "Anjing", "cat" to "Kucing", "rabbit" to "Kelinci", "bird" to "Burung").forEach { (valKey, label) ->
                    FilterChip(
                        selected = species == valKey,
                        onClick = { species = valKey },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = breed,
                onValueChange = { breed = it },
                label = "Ras Hewan *",
                placeholder = "Contoh: Golden Retriever, Domestik, Persia..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = ageMonths,
                onValueChange = { ageMonths = it },
                label = "Usia (Bulan) *",
                placeholder = "12",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Jenis Kelamin *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("male" to "Jantan", "female" to "Betina").forEach { (valKey, label) ->
                    FilterChip(
                        selected = gender == valKey,
                        onClick = { gender = valKey },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Ukuran Hewan *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("small" to "Kecil", "medium" to "Sedang", "large" to "Besar").forEach { (valKey, label) ->
                    FilterChip(
                        selected = sizeCategory == valKey,
                        onClick = { sizeCategory = valKey },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Tingkat Aktivitas *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("low" to "Rendah", "medium" to "Sedang", "high" to "Tinggi").forEach { (valKey, label) ->
                    FilterChip(
                        selected = activityLevel == valKey,
                        onClick = { activityLevel = valKey },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("Riwayat Medis & Karakter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = healthStatus,
                onValueChange = { healthStatus = it },
                label = "Kondisi Kesehatan *",
                placeholder = "Sehat, tidak ada cacat..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Status Vaksinasi *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnifectusChip(
                        text = "Sudah",
                        selected = vaccinationStatus,
                        onClick = { vaccinationStatus = true }
                    )
                AnifectusChip(
                        text = "Belum",
                        selected = !vaccinationStatus,
                        onClick = { vaccinationStatus = false }
                    )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Status Sterilisasi *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnifectusChip(
                        text = "Sudah",
                        selected = sterilizationStatus,
                        onClick = { sterilizationStatus = true }
                    )
                AnifectusChip(
                        text = "Belum",
                        selected = !sterilizationStatus,
                        onClick = { sterilizationStatus = false }
                    )
            }

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = temperament,
                onValueChange = { temperament = it },
                label = "Sifat / Karakter",
                placeholder = "Penurut, aktif, ramah anak..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = locationCity,
                onValueChange = { locationCity = it },
                label = "Kota Domisili Hewan *",
                placeholder = "Bandar Lampung"
            )

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = description,
                onValueChange = { description = it },
                label = "Deskripsi Lengkap *",
                placeholder = "Ceritakan latar belakang hewan, kebiasaan, dan kriteria adopter yang diharapkan...",
                singleLine = false,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isEdit) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.gagalimo.anifectus.ui.theme.BorderSoft)
                ) {
                    Text(
                        text = "Foto hewan tidak diubah pada halaman ini.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
            Text(
                "Foto Hewan * (${photoFiles.size}/5)",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                photoUris.forEachIndexed { index, uri ->
                    Box(modifier = Modifier.size(110.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Foto hewan ${index + 1}",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .clickable {
                                    photoUris = photoUris.filterIndexed { i, _ -> i != index }
                                    photoFiles = photoFiles.filterIndexed { i, _ -> i != index }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Hapus foto",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (photoFiles.size < 5) {
                    Card(
                        modifier = Modifier
                            .size(110.dp)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.gagalimo.anifectus.ui.theme.BorderSoft)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Galeri", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Card(
                        modifier = Modifier
                            .size(110.dp)
                            .clickable {
                                val file = File.createTempFile("animal_camera", ".jpg", context.cacheDir)
                                cameraFile = file
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                cameraLauncher.launch(uri)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.gagalimo.anifectus.ui.theme.BorderSoft)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Kamera", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Pilih hingga 5 foto dari galeri atau kamera. Foto otomatis dikompres ke JPEG maks 5 MB.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = if (isEdit) "Simpan Perubahan" else "Simpan & Publikasikan",
                isLoading = isSubmitting,
                enabled = isVerified,
                onClick = {
                    val age = ageMonths.toIntOrNull()
                    if (!isVerified) {
                        errorMessage = "Akun Anda belum terverifikasi oleh admin."
                        return@PrimaryButton
                    }
                    if (name.isBlank() || breed.isBlank() || description.isBlank() || locationCity.isBlank() || healthStatus.isBlank()) {
                        errorMessage = "Harap lengkapi semua bidang bertanda bintang (*)."
                        return@PrimaryButton
                    }
                    if (age == null || age !in 0..600) {
                        errorMessage = "Usia hewan harus berupa angka 0-600 bulan."
                        return@PrimaryButton
                    }
                    if (!isEdit && photoFiles.isEmpty()) {
                        errorMessage = "Pilih minimal 1 foto hewan."
                        return@PrimaryButton
                    }
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        val res = if (isEdit) {
                            animalRepository.updateAnimal(
                                id = animalId!!,
                                name = name.trim(),
                                species = species,
                                breed = breed.trim(),
                                ageMonths = age,
                                gender = gender,
                                sizeCategory = sizeCategory,
                                activityLevel = activityLevel,
                                healthStatus = healthStatus.trim(),
                                vaccinationStatus = vaccinationStatus,
                                sterilizationStatus = sterilizationStatus,
                                temperament = temperament.ifBlank { null },
                                description = description.trim(),
                                locationCity = locationCity.trim()
                            )
                        } else {
                            animalRepository.createAnimal(
                                name = name.trim(),
                                species = species,
                                breed = breed.trim(),
                                ageMonths = age,
                                gender = gender,
                                sizeCategory = sizeCategory,
                                activityLevel = activityLevel,
                                healthStatus = healthStatus.trim(),
                                vaccinationStatus = vaccinationStatus,
                                sterilizationStatus = sterilizationStatus,
                                temperament = temperament.ifBlank { null },
                                description = description.trim(),
                                locationCity = locationCity.trim(),
                                photoFiles = photoFiles
                            )
                        }
                        isSubmitting = false
                        res.fold(
                            onSuccess = { showSuccessDialog = true },
                            onFailure = { errorMessage = it.message ?: "Gagal menyimpan data hewan" }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(48.dp)) },
            title = { Text(if (isEdit) "Perubahan Disimpan" else "Hewan Berhasil Didaftarkan") },
            text = {
                Text(
                    if (isEdit) {
                        "Perubahan data hewan telah disimpan dan akan ditinjau ulang oleh Admin sebelum tampil di katalog."
                    } else {
                        "Postingan hewan Anda telah disimpan dan berstatus Pending Moderasi. Postingan akan tampil di katalog setelah disetujui Admin."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showSuccessDialog = false
                    onSuccess()
                }) {
                    Text("Kembali ke Daftar")
                }
            }
        )
    }
}

private fun uriToJpeg(context: Context, uri: Uri): File? = runCatching {
    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val maxDimension = 1600
            val scale = minOf(1f, maxDimension.toFloat() / maxOf(info.size.width, info.size.height))
            if (scale < 1f) {
                decoder.setTargetSize((info.size.width * scale).toInt(), (info.size.height * scale).toInt())
            }
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } ?: return null

    val file = File.createTempFile("animal_photo", ".jpg", context.cacheDir)
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
    bitmap.recycle()
    file
}.getOrNull()

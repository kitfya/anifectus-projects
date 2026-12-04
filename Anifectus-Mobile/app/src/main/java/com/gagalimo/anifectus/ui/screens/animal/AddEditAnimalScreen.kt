package com.gagalimo.anifectus.ui.screens.animal

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAnimalScreen(
    animalRepository: AnimalRepository,
    onSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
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

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri
            photoFile = runCatching {
                val file = File.createTempFile("animal_photo", ".jpg", context.cacheDir)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                file
            }.getOrNull()
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Tambah Data Hewan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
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

            Text("Identitas Hewan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Hewan *",
                placeholder = "Contoh: Milo, Luna..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Jenis Spesies *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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

            Text("Jenis Kelamin *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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

            Text("Ukuran Hewan *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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

            Text("Tingkat Aktivitas *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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
            Text("Riwayat Medis & Karakter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = healthStatus,
                onValueChange = { healthStatus = it },
                label = "Kondisi Kesehatan *",
                placeholder = "Sehat, tidak ada cacat..."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Status Vaksinasi *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = vaccinationStatus,
                    onClick = { vaccinationStatus = true },
                    label = { Text("Sudah") }
                )
                FilterChip(
                    selected = !vaccinationStatus,
                    onClick = { vaccinationStatus = false },
                    label = { Text("Belum") }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Status Sterilisasi *", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = sterilizationStatus,
                    onClick = { sterilizationStatus = true },
                    label = { Text("Sudah") }
                )
                FilterChip(
                    selected = !sterilizationStatus,
                    onClick = { sterilizationStatus = false },
                    label = { Text("Belum") }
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

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Foto hewan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Pilih Foto Hewan", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text("Ketuk untuk memilih foto (JPEG/PNG maks 5 MB)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Simpan & Publikasikan",
                isLoading = isSubmitting,
                onClick = {
                    val age = ageMonths.toIntOrNull()
                    if (name.isBlank() || breed.isBlank() || description.isBlank() || locationCity.isBlank() || healthStatus.isBlank()) {
                        errorMessage = "Harap lengkapi semua bidang bertanda bintang (*)."
                        return@PrimaryButton
                    }
                    if (age == null) {
                        errorMessage = "Usia hewan harus berupa angka (bulan)."
                        return@PrimaryButton
                    }
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        val res = animalRepository.createAnimal(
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
                            photoFiles = listOfNotNull(photoFile)
                        )
                        isSubmitting = false
                        res.fold(
                            onSuccess = { showSuccessDialog = true },
                            onFailure = { errorMessage = it.message ?: "Gagal menambahkan hewan" }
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
            title = { Text("Hewan Berhasil Didaftarkan") },
            text = { Text("Postingan hewan Anda telah disimpan dan berstatus Pending Moderasi. Postingan akan tampil di katalog setelah disetujui Admin.") },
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

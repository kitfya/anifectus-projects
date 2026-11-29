package com.gagalimo.anifectus.ui.screens.animal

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    var vaccinationStatus by remember { mutableStateOf("vaccinated") }
    var sterilizationStatus by remember { mutableStateOf("neutered") }
    var temperament by remember { mutableStateOf("Ramah, penurut, suka bermain") }
    var description by remember { mutableStateOf("") }
    var locationCity by remember { mutableStateOf("Bandar Lampung") }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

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
                listOf("dog" to "Anjing", "cat" to "Kucing", "rabbit" to "Kelinci").forEach { (valKey, label) ->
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
                label = "Kondisi Kesehatan",
                placeholder = "Sehat, tidak ada cacat..."
            )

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

            // Photo picker mock container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Foto Profil Hewan Siap Diunggah", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                    Text("Foto dokumentasi hewan (JPEG/PNG maks 5 MB)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Simpan & Publikasikan",
                isLoading = isSubmitting,
                onClick = {
                    if (name.isBlank() || breed.isBlank() || description.isBlank() || locationCity.isBlank()) {
                        errorMessage = "Harap lengkapi semua bidang bertanda bintang (*)."
                        return@PrimaryButton
                    }
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        val dummyPhoto = File.createTempFile("animal_photo", ".jpg")
                        dummyPhoto.writeBytes(ByteArray(100))

                        val res = animalRepository.createAnimal(
                            name = name.trim(),
                            species = species,
                            breed = breed.trim(),
                            ageMonths = ageMonths.toIntOrNull() ?: 12,
                            gender = gender,
                            sizeCategory = sizeCategory,
                            activityLevel = activityLevel,
                            healthStatus = healthStatus.ifBlank { null },
                            vaccinationStatus = vaccinationStatus,
                            sterilizationStatus = sterilizationStatus,
                            temperament = temperament.ifBlank { null },
                            description = description.trim(),
                            locationCity = locationCity.trim(),
                            photoFiles = listOf(dummyPhoto)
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

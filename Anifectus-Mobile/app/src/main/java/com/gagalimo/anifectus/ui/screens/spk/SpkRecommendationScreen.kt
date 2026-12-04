package com.gagalimo.anifectus.ui.screens.spk

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.SpkPreferenceRequest
import com.gagalimo.anifectus.data.model.SpkResult
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.data.repository.SpkRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SecondaryColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpkRecommendationScreen(
    spkRepository: SpkRepository,
    favoriteRepository: FavoriteRepository,
    onNavigateToAnimalDetail: (Int) -> Unit
) {
    var species by remember { mutableStateOf<String?>("dog") }
    var breed by remember { mutableStateOf("") }
    var ageOption by remember { mutableStateOf("Muda") } // "Semua", "Anak", "Muda", "Dewasa"
    var sizeCategory by remember { mutableStateOf<String?>("medium") }
    var activityLevel by remember { mutableStateOf<String?>("medium") }
    var city by remember { mutableStateOf("") }

    var recommendations by remember { mutableStateOf<SpkResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun calculateRecommendations() {
        val (ageMin, ageMax) = when (ageOption) {
            "Anak" -> Pair(0, 6)
            "Muda" -> Pair(6, 24)
            "Dewasa" -> Pair(24, 600)
            else -> Pair(null, null)
        }

        isLoading = true
        errorMessage = null
        scope.launch {
            val request = SpkPreferenceRequest(
                species = species,
                breed = breed.ifBlank { null },
                ageMin = ageMin,
                ageMax = ageMax,
                sizeCategory = sizeCategory,
                activityLevel = activityLevel,
                locationCity = city.ifBlank { null },
                ai = true
            )

            val result = spkRepository.getRecommendations(request)
            isLoading = false
            result.fold(
                onSuccess = { recommendations = it },
                onFailure = { errorMessage = it.message ?: "Gagal memproses rekomendasi" }
            )
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "SPK Rekomendasi Hewan",
                actions = {
                    if (recommendations != null) {
                        IconButton(onClick = { recommendations = null }) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Ulangi")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (recommendations == null) {
            // Questionnaire Form
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SecondaryColor.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SecondaryColor)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Algoritma Weighted Scoring akan menghitung kecocokan preferensi Anda dengan karakteristik hewan di sistem.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 1. Species
                Text("1. Jenis Hewan yang Anda Cari", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("dog" to "Anjing", "cat" to "Kucing", "rabbit" to "Kelinci").forEach { (valKey, label) ->
                        FilterChip(
                            selected = species == valKey,
                            onClick = { species = valKey },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Breed
                CustomTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = "2. Ras Khusus (Opsional)",
                    placeholder = "Contoh: Golden, Persia, Domestik..."
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Age
                Text("3. Preferensi Usia", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua", "Anak", "Muda", "Dewasa").forEach { opt ->
                        FilterChip(
                            selected = ageOption == opt,
                            onClick = { ageOption = opt },
                            label = { Text(opt) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Size category
                Text("4. Ukuran Hewan Sesuai Tempat Tinggal", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("small" to "Kecil", "medium" to "Sedang", "large" to "Besar").forEach { (valKey, label) ->
                        FilterChip(
                            selected = sizeCategory == valKey,
                            onClick = { sizeCategory = valKey },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Activity level
                Text("5. Tingkat Keaktifan yang Diharapkan", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("low" to "Santai (Rendah)", "medium" to "Sedang", "high" to "Sangat Aktif").forEach { (valKey, label) ->
                        FilterChip(
                            selected = activityLevel == valKey,
                            onClick = { activityLevel = valKey },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. City
                CustomTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = "6. Kota Domisili (Opsional)",
                    placeholder = "Contoh: Bandar Lampung, Jakarta..."
                )

                Spacer(modifier = Modifier.height(28.dp))

                PrimaryButton(
                    text = "Hitung Rekomendasi SPK",
                    isLoading = isLoading,
                    onClick = { calculateRecommendations() }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        } else {
            // Results list
            val result = recommendations!!
            val results = result.animals
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hasil Rekomendasi Teratas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { recommendations = null }) {
                        Text("Ubah Preferensi")
                    }
                }

                result.insight?.let { insight ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Saran AI",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = insight, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (results.isEmpty()) {
                    EmptyStateView(
                        title = "Tidak Ada Hewan yang Cocok",
                        message = "Belum ada hewan yang memenuhi batas ambang skor minimal. Coba longgarkan kriteria preferensi Anda.",
                        actionButton = {
                            Button(onClick = { recommendations = null }) {
                                Text("Atur Ulang Kriteria")
                            }
                        }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(results, key = { it.id }) { animal ->
                            AnimalCard(
                                animal = animal,
                                onClick = { onNavigateToAnimalDetail(animal.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

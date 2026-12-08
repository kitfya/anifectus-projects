package com.gagalimo.anifectus.ui.screens.spk

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.gagalimo.anifectus.data.repository.SpkRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.AnimalCard
import com.gagalimo.anifectus.ui.components.EmptyStateView
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.components.SectionHeader
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.PrimaryLightColor
import com.gagalimo.anifectus.ui.theme.TextPrimary
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

private data class QuizOption(val value: String, val title: String, val description: String)

private val housingOptions = listOf(
    QuizOption("apartment", "Apartemen / Kamar Kost", "Ruang terbatas tanpa halaman terbuka, cocok untuk anabul yang tenang dan mudah beradaptasi."),
    QuizOption("small_yard", "Rumah Halaman Kecil", "Terdapat area outdoor berpagar untuk anabul bermain santai dan berjemur."),
    QuizOption("large_yard", "Rumah Halaman Luas", "Banyak ruang terbuka yang leluasa untuk anabul aktif yang gemar berlari dan eksplorasi."),
    QuizOption("shared", "Bersama Keluarga / Teman", "Tinggal bersama orang lain yang juga berinteraksi dengan anabul setiap hari.")
)

private val speciesOptions = listOf("cat" to "Kucing", "dog" to "Anjing", "other" to "Hewan Yang lain")

private val sizeOptions = listOf(
    QuizOption("small", "Ukuran Kecil", "Mudah digendong, hemat ruang, dan praktis untuk mobilitas harian apartemen."),
    QuizOption("medium", "Ukuran Sedang", "Proporsi tubuh seimbang, lincah diajak bermain namun tetap nyaman di rumah."),
    QuizOption("large", "Ukuran Besar", "Postur gagah dan kokoh, membutuhkan area gerak serta porsi perawatan ekstra.")
)

private val activityOptions = listOf(
    QuizOption("low", "Sibuk / Waktu Terbatas (< 2 Jam)", "Sering beraktivitas di luar rumah, cocok dengan anabul tenang yang mandiri."),
    QuizOption("medium", "Cukup Luang (2 – 4 Jam)", "Punya waktu rutin pagi atau sore untuk bermain interaktif dan jalan-jalan."),
    QuizOption("high", "Sangat Luang & Suka Outdoor (> 4 Jam)", "Siap menemani anabul yang super aktif berlari, eksplorasi, dan latihan.")
)

private val experienceOptions = listOf(
    QuizOption("beginner", "Pemula (Baru Pertama Kali)", "Memprioritaskan anabul berkarakter lembut, penurut, dan mudah dirawat oleh pemula."),
    QuizOption("experienced", "Sudah Berpengalaman", "Terbiasa merawat dan melatih anabul dengan berbagai karakter unik."),
    QuizOption("kids", "Ada Anak Kecil di Rumah", "Mencari anabul yang sabar, penyayang, dan aman bermain bersama anak-anak."),
    QuizOption("other_pets", "Sudah Punya Anabul Lain", "Membutuhkan anabul yang mudah bersosialisasi dan rukun dengan hewan peliharaan lain.")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpkRecommendationScreen(
    spkRepository: SpkRepository,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var step by remember { mutableStateOf(0) }
    var housing by remember { mutableStateOf("apartment") }
    var species by remember { mutableStateOf("cat") }
    var sizeCategory by remember { mutableStateOf("small") }
    var activityLevel by remember { mutableStateOf("low") }
    var experience by remember { mutableStateOf("beginner") }

    var recommendations by remember { mutableStateOf<SpkResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun resetQuiz() {
        recommendations = null
        errorMessage = null
        step = 0
    }

    fun submit() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val request = SpkPreferenceRequest(
                species = species.takeIf { it != "other" },
                sizeCategory = sizeCategory,
                activityLevel = activityLevel
            )
            val result = spkRepository.getRecommendations(request)
            isLoading = false
            result.fold(
                onSuccess = { recommendations = it },
                onFailure = { errorMessage = it.message ?: "Gagal memproses rekomendasi" }
            )
        }
    }

    BackHandler {
        when {
            recommendations != null -> resetQuiz()
            step > 0 -> step--
            else -> onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = if (recommendations == null) "Kuis Kecocokan" else "Match Paw",
                subtitle = if (recommendations == null) "Langkah ${step + 1} dari 4" else "Temukan anabul yang paling cocok",
                canNavigateBack = recommendations == null && step > 0,
                onNavigateBack = { step-- },
                actions = {
                    if (recommendations != null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { resetQuiz() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.RestartAlt,
                                contentDescription = "Ulangi kuis",
                                tint = PrimaryColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    } else if (step == 0) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(BorderStroke(1.dp, BorderSoft), CircleShape)
                                .clickable(onClick = onNavigateBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup kuis", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        val result = recommendations
        if (result == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    QuizStepHeader(step)
                    Spacer(modifier = Modifier.height(16.dp))

                    when (step) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            housingOptions.forEach { option ->
                                QuizOptionCard(
                                    title = option.title,
                                    description = option.description,
                                    selected = housing == option.value,
                                    onClick = { housing = option.value }
                                )
                            }
                        }

                        1 -> {
                            Text("PILIH SPESIES", style = MaterialTheme.typography.labelMedium, color = TextTertiary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                speciesOptions.forEach { (value, label) ->
                                    AnifectusChip(
                                        text = label,
                                        selected = species == value,
                                        onClick = { species = value }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text("KATEGORI UKURAN TUBUH", style = MaterialTheme.typography.labelMedium, color = TextTertiary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                sizeOptions.forEach { option ->
                                    QuizOptionCard(
                                        title = option.title,
                                        description = option.description,
                                        selected = sizeCategory == option.value,
                                        onClick = { sizeCategory = option.value }
                                    )
                                }
                            }
                        }

                        2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activityOptions.forEach { option ->
                                QuizOptionCard(
                                    title = option.title,
                                    description = option.description,
                                    selected = activityLevel == option.value,
                                    onClick = { activityLevel = option.value }
                                )
                            }
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            experienceOptions.forEach { option ->
                                QuizOptionCard(
                                    title = option.title,
                                    description = option.description,
                                    selected = experience == option.value,
                                    onClick = { experience = option.value }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                Surface(shadowElevation = 12.dp) {
                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp)) {
                        errorMessage?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        PrimaryButton(
                            text = if (step < 3) "Lanjutkan" else "Lihat Hasil Cocok",
                            isLoading = isLoading,
                            onClick = {
                                if (step < 3) step++ else submit()
                            }
                        )
                    }
                }
            }
        } else {
            val results = result.animals
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title = "Rekomendasi Terbaik Untukmu!",
                        subtitle = "${results.size} anabul paling cocok dengan preferensimu",
                        actionLabel = "Ulangi",
                        onAction = { resetQuiz() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (results.isEmpty()) {
                    EmptyStateView(
                        title = "Tidak Ada Anabul yang Cocok",
                        message = "Belum ada anabul yang memenuhi kriteria. Coba longgarkan preferensimu.",
                        modifier = Modifier.weight(1f),
                        actionButton = {
                            Button(
                                onClick = { resetQuiz() },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Ulangi Kuis")
                            }
                        }
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(results, key = { it.id }) { animal ->
                            AnimalCard(
                                animal = animal,
                                onClick = { onNavigateToAnimalDetail(animal.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizStepHeader(step: Int) {
    val (category, headline, description) = when (step) {
        0 -> Triple(
            "Tempat Tinggal",
            "Bagaimana kondisi tempat\ntinggal kamu saat ini?",
            "Kami akan menyesuaikan rekomendasi dengan ruang yang tersedia di rumahmu."
        )
        1 -> Triple(
            "Preferensi Anabul",
            "Jenis dan ukuran anabul apa\nyang kamu cari?",
            "Pilih kategori jenis dan proporsi ukuran tubuh yang paling sesuai dengan kenyamananmu."
        )
        2 -> Triple(
            "Gaya Hidup",
            "Berapa banyak waktu luangmu\nuntuk menemani anabul?",
            "Kami akan menyelaraskan ritme harianmu dengan tingkat energi anabul agar tidak mudah stres."
        )
        else -> Triple(
            "Pengalaman & Rumah",
            "Bagaimana pengalaman dan\nsuasana di rumahmu?",
            "Membantu mencocokkan karakter anabul yang ramah pemula, anak-anak, maupun hewan peliharaan lain."
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = CircleShape, color = PrimaryLightColor) {
            Text(
                text = "LANGKAH ${step + 1} DARI 4",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        Text(category, style = MaterialTheme.typography.labelMedium, color = TextTertiary)
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = headline,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary
    )
}

@Composable
private fun QuizOptionCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PrimaryLightColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) PrimaryColor else BorderSoft),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) PrimaryColor else Color.Transparent)
                    .border(2.dp, if (selected) PrimaryColor else BorderSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

package com.gagalimo.anifectus.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnimalCard
import com.gagalimo.anifectus.ui.components.EmptyStateView
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.components.SectionHeader
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.PrimaryLightColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    animalRepository: AnimalRepository,
    authRepository: AuthRepository,
    favoriteRepository: FavoriteRepository,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateToCatalog: (String?) -> Unit,
    onNavigateToSpk: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToForum: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var selectedCategory by remember { mutableStateOf("Semua") }
    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var favoritesMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val location = "Bandar Lampung, Rajabasa"
    val isPetOwner = currentUser?.role == "pet_owner"

    val categories = listOf("Semua", "Anjing", "Kucing", "Kelinci", "Burung")

    val speciesParam = when (selectedCategory) {
        "Anjing" -> "dog"
        "Kucing" -> "cat"
        "Kelinci" -> "rabbit"
        "Burung" -> "bird"
        else -> null
    }

    fun loadData() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = animalRepository.getAnimals(
                filter = AnimalFilter(species = speciesParam),
                page = 1
            )
            isLoading = false
            result.fold(
                onSuccess = { animals = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat katalog" }
            )

            if (!isPetOwner) {
                val favResult = favoriteRepository.getFavorites()
                favResult.onSuccess { list ->
                    favoritesMap = list.associate { it.animalId to it.id }
                }
            }
        }
    }

    LaunchedEffect(selectedCategory) {
        loadData()
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(PrimaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Anifectus",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderCircleButton(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Pesan",
                        onClick = onNavigateToForum
                    )
                    HeaderCircleButton(
                        icon = Icons.Default.Notifications,
                        contentDescription = "Notifikasi",
                        onClick = onNavigateToNotifications
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Halo, ${currentUser?.name?.substringBefore(' ') ?: "Sahabat Anifectus"}! 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PrimaryColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = location,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onNavigateToCatalog(null) },
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BorderSoft),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = PrimaryColor,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Cari anabul impianmu (ras, usia)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isPetOwner) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(SoftCream)
                            .clickable { onNavigateToSpk() }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Rekomendasi Pintar",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Bingung pilih anabul yang cocok?",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ikuti Smart Pet Match Quiz untuk temukan sahabat terbaik sesuai gaya hidupmu!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onNavigateToSpk,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text("Mulai Quiz", style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(PrimaryLightColor.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = PrimaryColor,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }
            }

            item {
                Column {
                    SectionHeader(
                        title = "Kategori Anabul",
                        actionLabel = "Lihat Semua",
                        onAction = { onNavigateToCatalog(null) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { category ->
                            AnifectusChip(
                                text = category,
                                selected = selectedCategory == category,
                                leadingIcon = if (category == "Semua") Icons.Default.GridView else Icons.Default.Pets,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (selectedCategory == "Semua") "Anabul Siap Adopsi" else "$selectedCategory Siap Adopsi",
                    subtitle = "Di sekitar Bandar Lampung",
                    actionLabel = "Lihat Semua",
                    onAction = { onNavigateToCatalog(speciesParam) }
                )
            }

            when {
                isLoading -> {
                    item {
                        LoadingView(modifier = Modifier.height(200.dp))
                    }
                }
                errorMessage != null -> {
                    item {
                        ErrorView(
                            message = errorMessage!!,
                            onRetry = { loadData() },
                            modifier = Modifier.height(240.dp)
                        )
                    }
                }
                animals.isEmpty() -> {
                    item {
                        EmptyStateView(
                            title = "Belum Ada Hewan",
                            message = "Belum ada hewan yang tersedia untuk kategori ini saat ini.",
                            modifier = Modifier.height(240.dp)
                        )
                    }
                }
                else -> {
                    animals.chunked(2).forEach { rowAnimals ->
                        item(key = rowAnimals.first().id) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowAnimals.forEach { animal ->
                                    val isFav = favoritesMap.containsKey(animal.id)
                                    AnimalCard(
                                        animal = animal,
                                        isFavorite = isFav,
                                        onClick = { onNavigateToAnimalDetail(animal.id) },
                                        modifier = Modifier.weight(1f),
                                        onToggleFavorite = if (isPetOwner) {
                                            null
                                        } else {
                                            {
                                                scope.launch {
                                                    if (isFav) {
                                                        val favId = favoritesMap[animal.id]
                                                        if (favId != null) {
                                                            favoriteRepository.removeFavorite(favId)
                                                            favoritesMap = favoritesMap - animal.id
                                                        }
                                                    } else {
                                                        val res = favoriteRepository.addFavorite(animal.id)
                                                        res.onSuccess { item ->
                                                            favoritesMap = favoritesMap + (animal.id to item.id)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                                if (rowAnimals.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

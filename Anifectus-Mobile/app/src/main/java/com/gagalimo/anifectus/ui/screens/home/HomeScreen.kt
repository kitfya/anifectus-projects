package com.gagalimo.anifectus.ui.screens.home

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.model.UserDto
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.AnimalCard
import com.gagalimo.anifectus.ui.components.EmptyStateView
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SecondaryColor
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
    onNavigateToFavorites: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var selectedCategory by remember { mutableStateOf("Semua") }
    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var favoritesMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) } // animalId to favoriteId
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    val categories = listOf("Semua", "Anjing", "Kucing", "Kelinci", "Burung")

    fun loadData() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val speciesParam = when (selectedCategory) {
                "Anjing" -> "dog"
                "Kucing" -> "cat"
                "Kelinci" -> "rabbit"
                "Burung" -> "bird"
                else -> null
            }
            val result = animalRepository.getAnimals(
                filter = AnimalFilter(species = speciesParam),
                page = 1
            )
            isLoading = false
            result.fold(
                onSuccess = { animals = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat katalog" }
            )

            // load favorites
            val favResult = favoriteRepository.getFavorites()
            favResult.onSuccess { list ->
                favoritesMap = list.associate { it.animalId to it.id }
            }
        }
    }

    LaunchedEffect(selectedCategory) {
        loadData()
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Halo, ${currentUser?.name ?: "Sahabat Anifectus"}! 👋",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (currentUser?.role == "pet_owner") "Akun Pemilik Hewan" else "Temukan hewan kesayanganmu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        IconButton(onClick = onNavigateToFavorites) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Favorit",
                                tint = Color.Red
                            )
                        }
                        IconButton(onClick = onNavigateToNotifications) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifikasi",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Search Bar Trigger
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigateToCatalog(null) },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Cari ras, spesies, atau kota...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // SPK Recommendation Banner (UC-10)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateToSpk() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(PrimaryColor, SecondaryColor)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Sistem Rekomendasi SPK",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Bingung memilih hewan yang cocok? Temukan kecocokan berdasarkan lingkungan rumah dan gaya hidupmu!",
                                color = Color.White.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onNavigateToSpk,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = PrimaryColor
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Mulai Pencocokan",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Category Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            leadingIcon = {
                                when (category) {
                                    "Anjing" -> Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                                    "Kucing" -> Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                                    else -> null
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryColor,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hewan Siap Diadopsi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onNavigateToCatalog(null) }) {
                        Text("Lihat Semua")
                    }
                }
            }

            // Animal List State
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
                    items(animals, key = { it.id }) { animal ->
                        val isFav = favoritesMap.containsKey(animal.id)
                        AnimalCard(
                            animal = animal,
                            isFavorite = isFav,
                            onClick = { onNavigateToAnimalDetail(animal.id) },
                            onToggleFavorite = {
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
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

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
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.AnimalCard
import com.gagalimo.anifectus.ui.components.EmptyStateView
import com.gagalimo.anifectus.ui.components.ErrorView
import com.gagalimo.anifectus.ui.components.LoadingView
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.SoftPeach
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
    onNavigateToConversations: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var selectedCategory by remember { mutableStateOf("Semua") }
    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var favoritesMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) } // animalId to favoriteId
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
            Surface(color = MaterialTheme.colorScheme.background) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row {
                        IconButton(onClick = onNavigateToNotifications) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifikasi",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onNavigateToConversations) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Pesan",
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
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Halo, ${currentUser?.name?.substringBefore(' ') ?: "Sahabat Anifectus"}! 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = location,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .clickable { onNavigateToCatalog(null) },
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(50)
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
                            text = "Cari anabul impianmu (ras, usia)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isPetOwner) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onNavigateToSpk() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCream)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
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
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Bingung pilih anabul yang cocok?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ikuti Smart Pet Match Quiz untuk temukan sahabat terbaik sesuai gaya hidupmu!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onNavigateToSpk,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Mulai Quiz Sekarang",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier.size(76.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = SoftPeach,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }
            }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kategori Anabul",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { onNavigateToCatalog(null) }) {
                            Text(
                                text = "Lihat Semua",
                                color = PrimaryColor,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { category ->
                            val isSelected = selectedCategory == category
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedCategory = category },
                                color = if (isSelected) PrimaryColor else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(50),
                                border = if (isSelected) null else BorderStroke(1.dp, SoftPeach)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (category == "Semua") Icons.Default.GridView else Icons.Default.Pets,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedCategory == "Semua") "Anabul Siap Adopsi" else "$selectedCategory Siap Adopsi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { onNavigateToCatalog(speciesParam) }) {
                            Text(
                                text = "Lihat Semua",
                                color = PrimaryColor,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Text(
                        text = "Di sekitar Bandar Lampung",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

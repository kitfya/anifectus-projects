package com.gagalimo.anifectus.ui.screens.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    animalRepository: AnimalRepository,
    favoriteRepository: FavoriteRepository,
    authRepository: AuthRepository,
    initialSpecies: String? = null,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val isAdopter = currentUser?.role == "adopter"

    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecies by remember { mutableStateOf(initialSpecies) }
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var selectedSize by remember { mutableStateOf<String?>(null) }
    var selectedActivity by remember { mutableStateOf<String?>(null) }
    var selectedSort by remember { mutableStateOf("newest") }

    var showFilterSheet by remember { mutableStateOf(false) }

    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var favoritesMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun fetchAnimals() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = animalRepository.getAnimals(
                filter = AnimalFilter(
                    query = searchQuery,
                    species = selectedSpecies,
                    gender = selectedGender,
                    sizeCategory = selectedSize,
                    activityLevel = selectedActivity,
                    sort = selectedSort
                ),
                page = 1
            )
            isLoading = false
            result.fold(
                onSuccess = { animals = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat katalog" }
            )

            if (isAdopter) {
                val favResult = favoriteRepository.getFavorites()
                favResult.onSuccess { list ->
                    favoritesMap = list.associate { it.animalId to it.id }
                }
            }
        }
    }

    LaunchedEffect(searchQuery, selectedSpecies, selectedGender, selectedSize, selectedActivity, selectedSort, isAdopter) {
        delay(350)
        fetchAnimals()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Katalog Adopsi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (selectedSpecies != null || selectedGender != null || selectedSize != null || selectedActivity != null) PrimaryColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Cari nama, ras, atau deskripsi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { fetchAnimals() })
            )

            // Active Filter Chips indicator
            val speciesLabels = mapOf("dog" to "Anjing", "cat" to "Kucing", "rabbit" to "Kelinci", "bird" to "Burung")
            val genderLabels = mapOf("male" to "Jantan", "female" to "Betina")
            val sizeLabels = mapOf("small" to "Kecil", "medium" to "Sedang", "large" to "Besar")
            val activityLabels = mapOf("low" to "Rendah", "medium" to "Sedang", "high" to "Tinggi")

            val activeFilters = listOfNotNull(
                selectedSpecies?.let { "Spesies: ${speciesLabels[it] ?: it}" },
                selectedGender?.let { "Gender: ${genderLabels[it] ?: it}" },
                selectedSize?.let { "Ukuran: ${sizeLabels[it] ?: it}" },
                selectedActivity?.let { "Aktivitas: ${activityLabels[it] ?: it}" }
            )

            if (activeFilters.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Aktif:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            selectedSpecies = null
                            selectedGender = null
                            selectedSize = null
                            selectedActivity = null
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Reset Semua", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Results List
            when {
                isLoading -> {
                    LoadingView(modifier = Modifier.weight(1f))
                }
                errorMessage != null -> {
                    ErrorView(
                        message = errorMessage!!,
                        onRetry = { fetchAnimals() },
                        modifier = Modifier.weight(1f)
                    )
                }
                animals.isEmpty() -> {
                    EmptyStateView(
                        title = "Hewan Tidak Ditemukan",
                        message = "Coba ubah kata kunci pencarian atau longgarkan filter Anda.",
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(animals, key = { it.id }) { animal ->
                            val isFav = favoritesMap.containsKey(animal.id)
                            AnimalCard(
                                animal = animal,
                                isFavorite = isFav,
                                onClick = { onNavigateToAnimalDetail(animal.id) },
                                onToggleFavorite = if (isAdopter) {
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
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Pencarian",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        selectedSpecies = null
                        selectedGender = null
                        selectedSize = null
                        selectedActivity = null
                        selectedSort = "newest"
                    }) {
                        Text("Reset")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Species
                Text("Spesies", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua" to null, "Anjing" to "dog", "Kucing" to "cat", "Kelinci" to "rabbit", "Burung" to "bird").forEach { (label, value) ->
                        FilterChip(
                            selected = selectedSpecies == value,
                            onClick = { selectedSpecies = value },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Gender
                Text("Jenis Kelamin", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua" to null, "Jantan" to "male", "Betina" to "female").forEach { (label, value) ->
                        FilterChip(
                            selected = selectedGender == value,
                            onClick = { selectedGender = value },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Size
                Text("Ukuran Hewan", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua" to null, "Kecil" to "small", "Sedang" to "medium", "Besar" to "large").forEach { (label, value) ->
                        FilterChip(
                            selected = selectedSize == value,
                            onClick = { selectedSize = value },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Activity Level
                Text("Tingkat Aktivitas", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua" to null, "Rendah" to "low", "Sedang" to "medium", "Tinggi" to "high").forEach { (label, value) ->
                        FilterChip(
                            selected = selectedActivity == value,
                            onClick = { selectedActivity = value },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    text = "Terapkan Filter",
                    onClick = { showFilterSheet = false }
                )
            }
        }
    }
}

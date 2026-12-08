package com.gagalimo.anifectus.ui.screens.catalog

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    var breedQuery by remember { mutableStateOf("") }
    var locationQuery by remember { mutableStateOf("") }
    var ageMinQuery by remember { mutableStateOf("") }
    var ageMaxQuery by remember { mutableStateOf("") }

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
                    breed = breedQuery.ifBlank { null },
                    gender = selectedGender,
                    sizeCategory = selectedSize,
                    activityLevel = selectedActivity,
                    locationCity = locationQuery.ifBlank { null },
                    ageMin = ageMinQuery.toIntOrNull(),
                    ageMax = ageMaxQuery.toIntOrNull(),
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

    LaunchedEffect(searchQuery, selectedSpecies, selectedGender, selectedSize, selectedActivity, selectedSort, breedQuery, locationQuery, ageMinQuery, ageMaxQuery, isAdopter) {
        delay(350)
        fetchAnimals()
    }

    val hasActiveFilters = selectedSpecies != null || selectedGender != null ||
            selectedSize != null || selectedActivity != null || breedQuery.isNotBlank() ||
            locationQuery.isNotBlank() || ageMinQuery.isNotBlank() || ageMaxQuery.isNotBlank()

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Katalog Adopsi",
                subtitle = "Temukan sahabat berbulu di sekitarmu",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, BorderSoft, CircleShape)
                            .clickable { showFilterSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filter",
                            tint = if (hasActiveFilters) PrimaryColor else TextSecondary,
                            modifier = Modifier.size(20.dp)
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .height(52.dp),
                placeholder = {
                    Text(
                        "Cari nama, ras, atau deskripsi...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = PrimaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = PrimaryColor,
                    unfocusedBorderColor = BorderSoft,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { fetchAnimals() })
            )

            if (hasActiveFilters) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter aktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryColor
                    )
                    TextButton(
                        onClick = {
                            selectedSpecies = null
                            selectedGender = null
                            selectedSize = null
                            selectedActivity = null
                            breedQuery = ""
                            locationQuery = ""
                            ageMinQuery = ""
                            ageMaxQuery = ""
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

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
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = "${animals.size} anabul ditemukan",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }

                        items(animals, key = { it.id }) { animal ->
                            val isFav = favoritesMap.containsKey(animal.id)
                            AnimalCard(
                                animal = animal,
                                isFavorite = isFav,
                                onClick = { onNavigateToAnimalDetail(animal.id) },
                                modifier = Modifier.fillMaxWidth(),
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

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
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
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        selectedSpecies = null
                        selectedGender = null
                        selectedSize = null
                        selectedActivity = null
                        selectedSort = "newest"
                        breedQuery = ""
                        locationQuery = ""
                        ageMinQuery = ""
                        ageMaxQuery = ""
                    }) {
                        Text("Reset", color = PrimaryColor)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                FilterSection(
                    title = "Spesies",
                    options = listOf("Semua" to null, "Anjing" to "dog", "Kucing" to "cat", "Kelinci" to "rabbit", "Burung" to "bird"),
                    selected = selectedSpecies,
                    onSelect = { selectedSpecies = it }
                )

                FilterSection(
                    title = "Jenis Kelamin",
                    options = listOf("Semua" to null, "Jantan" to "male", "Betina" to "female"),
                    selected = selectedGender,
                    onSelect = { selectedGender = it }
                )

                FilterSection(
                    title = "Ukuran Hewan",
                    options = listOf("Semua" to null, "Kecil" to "small", "Sedang" to "medium", "Besar" to "large"),
                    selected = selectedSize,
                    onSelect = { selectedSize = it }
                )

                FilterSection(
                    title = "Tingkat Aktivitas",
                    options = listOf("Semua" to null, "Rendah" to "low", "Sedang" to "medium", "Tinggi" to "high"),
                    selected = selectedActivity,
                    onSelect = { selectedActivity = it }
                )

                FilterSection(
                    title = "Urutkan",
                    options = listOf("Terbaru" to "newest", "Termurah" to "cheapest"),
                    selected = selectedSort,
                    onSelect = { selectedSort = it ?: "newest" }
                )

                Spacer(modifier = Modifier.height(2.dp))

                CustomTextField(
                    value = breedQuery,
                    onValueChange = { breedQuery = it },
                    label = "Ras (opsional)",
                    placeholder = "Contoh: Golden, Persia",
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CustomTextField(
                        value = ageMinQuery,
                        onValueChange = { ageMinQuery = it.filter(Char::isDigit) },
                        label = "Usia min (bulan)",
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = ageMaxQuery,
                        onValueChange = { ageMaxQuery = it.filter(Char::isDigit) },
                        label = "Usia maks (bulan)",
                        placeholder = "120",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                CustomTextField(
                    value = locationQuery,
                    onValueChange = { locationQuery = it },
                    label = "Lokasi (opsional)",
                    placeholder = "Contoh: Bandar Lampung",
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    text = "Terapkan Filter",
                    onClick = { showFilterSheet = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    title: String,
    options: List<Pair<String, String?>>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, value) ->
            AnifectusChip(
                text = label,
                selected = selected == value,
                onClick = { onSelect(value) }
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

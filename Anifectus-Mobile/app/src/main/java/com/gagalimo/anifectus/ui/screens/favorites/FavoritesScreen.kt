package com.gagalimo.anifectus.ui.screens.favorites

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.FavoriteItemDto
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    favoriteRepository: FavoriteRepository,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var favorites by remember { mutableStateOf<List<FavoriteItemDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecies by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadFavorites() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = favoriteRepository.getFavorites()
            isLoading = false
            result.fold(
                onSuccess = { favorites = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat favorit" }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadFavorites()
    }

    val catCount = favorites.count { it.animal?.species == "cat" }
    val dogCount = favorites.count { it.animal?.species == "dog" }
    val otherCount = favorites.size - catCount - dogCount

    val filtered = favorites.filter { item ->
        val animal = item.animal ?: return@filter false
        val matchesSearch = searchQuery.isBlank() ||
            animal.name.contains(searchQuery, ignoreCase = true) ||
            animal.breed.contains(searchQuery, ignoreCase = true) ||
            animal.locationCity.contains(searchQuery, ignoreCase = true)
        val matchesSpecies = when (selectedSpecies) {
            null -> true
            "other" -> animal.species !in listOf("cat", "dog")
            else -> animal.species == selectedSpecies
        }
        matchesSearch && matchesSpecies
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Anabul Favorit",
                subtitle = "Anabul yang kamu simpan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadFavorites() },
                modifier = Modifier.padding(innerPadding)
            )
            favorites.isEmpty() -> EmptyStateView(
                title = "Belum Ada Favorit",
                message = "Tandai hewan favorit Anda dengan menekan ikon hati pada katalog atau halaman detail.",
                icon = Icons.Default.Favorite,
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .height(52.dp),
                        placeholder = {
                            Text(
                                "Cari anabul favorit...",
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
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = PrimaryColor,
                            unfocusedBorderColor = BorderSoft
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnifectusChip(
                            text = "Semua ${favorites.size}",
                            selected = selectedSpecies == null,
                            onClick = { selectedSpecies = null }
                        )
                        AnifectusChip(
                            text = "Kucing $catCount",
                            selected = selectedSpecies == "cat",
                            onClick = { selectedSpecies = "cat" }
                        )
                        AnifectusChip(
                            text = "Anjing $dogCount",
                            selected = selectedSpecies == "dog",
                            onClick = { selectedSpecies = "dog" }
                        )
                        AnifectusChip(
                            text = "Lainnya $otherCount",
                            selected = selectedSpecies == "other",
                            onClick = { selectedSpecies = "other" }
                        )
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateView(
                            title = "Tidak Ada Hasil",
                            message = "Coba ubah kata kunci atau filter jenis hewan.",
                            icon = Icons.Default.Search
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                item.animal?.let { pet ->
                                    AnimalCard(
                                        animal = pet,
                                        isFavorite = true,
                                        onClick = { onNavigateToAnimalDetail(pet.id) },
                                        onToggleFavorite = {
                                            scope.launch {
                                                favoriteRepository.removeFavorite(item.id)
                                                favorites = favorites.filter { it.id != item.id }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.gagalimo.anifectus.ui.screens.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.model.FavoriteItemDto
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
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

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Hewan Favorit",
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(favorites, key = { it.id }) { item ->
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

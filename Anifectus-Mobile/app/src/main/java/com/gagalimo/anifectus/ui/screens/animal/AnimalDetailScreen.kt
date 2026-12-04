package com.gagalimo.anifectus.ui.screens.animal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SecondaryColor
import kotlinx.coroutines.launch

@Composable
fun AnimalDetailScreen(
    animalId: Int,
    animalRepository: AnimalRepository,
    authRepository: AuthRepository,
    favoriteRepository: FavoriteRepository,
    onNavigateToAdoptionForm: (Int) -> Unit,
    onNavigateToChat: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val isAdopter = currentUser?.role == "adopter"
    var animal by remember { mutableStateOf<AnimalDto?>(null) }
    var isFavorite by remember { mutableStateOf(false) }
    var favoriteId by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadData() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = animalRepository.getAnimalDetail(animalId)
            isLoading = false
            result.fold(
                onSuccess = { animal = it },
                onFailure = { errorMessage = it.message ?: "Gagal memuat detail hewan" }
            )

            // check favorite
            if (isAdopter) {
                val favResult = favoriteRepository.getFavorites()
                favResult.onSuccess { list ->
                    val fav = list.firstOrNull { it.animalId == animalId }
                    isFavorite = fav != null
                    favoriteId = fav?.id
                }
            }
        }
    }

    LaunchedEffect(animalId, currentUser?.id) {
        loadData()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = animal?.name ?: "Detail Hewan",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (isAdopter) {
                        IconButton(onClick = {
                            scope.launch {
                                if (isFavorite && favoriteId != null) {
                                    favoriteRepository.removeFavorite(favoriteId!!)
                                    isFavorite = false
                                    favoriteId = null
                                } else {
                                    val res = favoriteRepository.addFavorite(animalId)
                                    res.onSuccess {
                                        isFavorite = true
                                        favoriteId = it.id
                                    }
                                }
                            }
                        }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorit",
                                tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val isOwner = animal?.owner?.id == currentUser?.id
            if (animal != null && (isAdopter || isOwner)) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isAdopter) {
                            animal?.owner?.let { owner ->
                                if (owner.id != currentUser?.id) {
                                    OutlinedButton(
                                        onClick = { onNavigateToChat(owner.id) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Chat")
                                    }
                                }
                            }

                            val canAdopt = animal?.adoptionStatus == "available"

                            PrimaryButton(
                                text = if (!canAdopt) "Tidak Tersedia" else "Ajukan Adopsi",
                                onClick = { onNavigateToAdoptionForm(animalId) },
                                enabled = canAdopt,
                                modifier = Modifier.weight(2f)
                            )
                        } else {
                            PrimaryButton(
                                text = "Hewan Milik Anda",
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadData() },
                modifier = Modifier.padding(innerPadding)
            )
            animal != null -> {
                val pet = animal!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Photo
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        AsyncImage(
                            model = pet.primaryPhotoUrl,
                            contentDescription = pet.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Status badge on image
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                        ) {
                            StatusBadge(status = pet.adoptionStatus)
                        }
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = pet.formattedAge,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                        }

                        Text(
                            text = "${pet.displaySpecies} • ${pet.breed}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = pet.locationCity,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Attributes Chips Grid
                        Text("Informasi Karakteristik", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AttributeCard(label = "Jenis Kelamin", value = pet.displayGender, modifier = Modifier.weight(1f))
                            AttributeCard(label = "Ukuran", value = pet.sizeCategory.replaceFirstChar { it.uppercase() }, modifier = Modifier.weight(1f))
                            AttributeCard(label = "Aktivitas", value = pet.activityLevel.replaceFirstChar { it.uppercase() }, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Health Info Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Riwayat Kesehatan & Perawatan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("Vaksin: ${if (pet.vaccinationStatus) "Sudah" else "Belum"}") }
                                    )
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("Steril: ${if (pet.sterilizationStatus) "Sudah" else "Belum"}") }
                                    )
                                }
                                if (!pet.healthStatus.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Kondisi: ${pet.healthStatus}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!pet.temperament.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Sifat / Karakter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pet.temperament!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Deskripsi", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pet.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Owner Profile Card
                        pet.owner?.let { owner ->
                            Text("Pemilik / Pemberi Hewan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = PrimaryColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = owner.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = if (owner.role == "pet_owner") "Pet Shelter / Owner" else "Member",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    }
}

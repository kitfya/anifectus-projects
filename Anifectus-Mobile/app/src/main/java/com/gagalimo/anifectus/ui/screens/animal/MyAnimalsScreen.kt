package com.gagalimo.anifectus.ui.screens.animal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import kotlinx.coroutines.launch

@Composable
fun MyAnimalsScreen(
    animalRepository: AnimalRepository,
    onNavigateToAddAnimal: () -> Unit,
    onNavigateToAnimalDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var animals by remember { mutableStateOf<List<AnimalDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var animalToDelete by remember { mutableStateOf<AnimalDto?>(null) }

    val scope = rememberCoroutineScope()

    fun loadMyAnimals() {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = animalRepository.getMyAnimals()
            isLoading = false
            result.fold(
                onSuccess = { animals = it.data },
                onFailure = { errorMessage = it.message ?: "Gagal memuat hewan saya" }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadMyAnimals()
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Hewan Peliharaan Saya",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddAnimal,
                containerColor = PrimaryColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Hewan")
            }
        }
    ) { innerPadding ->
        when {
            isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null -> ErrorView(
                message = errorMessage!!,
                onRetry = { loadMyAnimals() },
                modifier = Modifier.padding(innerPadding)
            )
            animals.isEmpty() -> EmptyStateView(
                title = "Belum Ada Hewan Terdaftar",
                message = "Anda belum mempublikasikan hewan untuk adopsi. Tekan tombol + untuk menambahkan profil hewan baru.",
                icon = Icons.Default.Pets,
                modifier = Modifier.padding(innerPadding),
                actionButton = {
                    Button(onClick = onNavigateToAddAnimal) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Hewan Sekarang")
                    }
                }
            )
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(animals, key = { it.id }) { animal ->
                        MyAnimalCard(
                            animal = animal,
                            onClick = { onNavigateToAnimalDetail(animal.id) },
                            onDelete = { animalToDelete = animal }
                        )
                    }
                }
            }
        }
    }

    if (animalToDelete != null) {
        AlertDialog(
            onDismissRequest = { animalToDelete = null },
            title = { Text("Hapus Hewan?") },
            text = { Text("Apakah Anda yakin ingin menghapus data '${animalToDelete?.name}'? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = animalToDelete!!.id
                        animalToDelete = null
                        scope.launch {
                            animalRepository.deleteAnimal(id)
                            animals = animals.filter { it.id != id }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { animalToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun MyAnimalCard(
    animal: AnimalDto,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = animal.primaryPhotoUrl,
                contentDescription = animal.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = animal.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${animal.displaySpecies} • ${animal.breed}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(status = animal.moderationStatus)
                    StatusBadge(status = animal.adoptionStatus)
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}

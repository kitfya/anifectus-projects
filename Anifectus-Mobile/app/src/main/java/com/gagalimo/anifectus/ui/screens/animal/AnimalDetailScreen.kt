package com.gagalimo.anifectus.ui.screens.animal

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.local.TokenManager
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.repository.AnimalRepository
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.data.repository.FavoriteRepository
import com.gagalimo.anifectus.ui.components.*
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.PrimaryLightColor
import com.gagalimo.anifectus.ui.theme.SecondaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.StatusSuccessDark
import com.gagalimo.anifectus.ui.theme.StatusSuccessLight
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun AnimalDetailScreen(
    animalId: Int,
    animalRepository: AnimalRepository,
    authRepository: AuthRepository,
    favoriteRepository: FavoriteRepository,
    onNavigateToAdoptionForm: (Int) -> Unit,
    onNavigateToForum: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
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

    fun shareAnimal() {
        scope.launch {
            val baseUrl = TokenManager(context).getBaseUrl()
            val webBase = baseUrl.removeSuffix("api/v1/").trimEnd('/')
            val shareText = "Lihat ${animal?.name ?: "hewan ini"} di Anifectus: $webBase/hewan/$animalId"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Hewan"))
        }
    }

    fun toggleFavorite() {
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
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Detail Anabul",
                subtitle = animal?.name,
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircleActionButton(
                            icon = Icons.Default.Share,
                            contentDescription = "Bagikan",
                            onClick = ::shareAnimal
                        )
                        if (isAdopter) {
                            CircleActionButton(
                                icon = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorit",
                                onClick = ::toggleFavorite,
                                tint = if (isFavorite) PrimaryColor else SecondaryColor
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val isOwner = animal?.owner?.id == currentUser?.id
            if (animal != null && (isAdopter || isOwner)) {
                val isAdopterNotOwner = isAdopter && !isOwner
                Surface(
                    color = Color.White.copy(alpha = 0.97f),
                    shadowElevation = 16.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BorderSoft, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isAdopterNotOwner) {
                                OutlinedButton(
                                    onClick = onNavigateToForum,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, BorderSoft),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Diskusi", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            val canAdopt = animal?.adoptionStatus == "available"

                            PrimaryButton(
                                text = when {
                                    isOwner -> "Hewan Milik Anda"
                                    !canAdopt -> "Tidak Tersedia"
                                    else -> "Ajukan Adopsi"
                                },
                                onClick = { if (!isOwner) onNavigateToAdoptionForm(animalId) },
                                enabled = !isOwner && canAdopt,
                                modifier = Modifier.weight(if (isAdopterNotOwner) 2f else 1f)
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp)
                    ) {
                        AsyncImage(
                            model = pet.primaryPhotoUrl,
                            contentDescription = pet.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            StatusBadge(status = pet.adoptionStatus)
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PrimaryLightColor.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = pet.formattedAge,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${pet.displaySpecies} • ${pet.breed} • ${pet.displayGender}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = pet.locationCity.ifBlank { "Lokasi belum diatur" },
                                style = MaterialTheme.typography.labelMedium,
                                color = TextTertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Tentang ${pet.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pet.description.ifBlank { "Belum ada deskripsi untuk anabul ini." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Karakteristik",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AttributeCard(label = "Gender", value = pet.displayGender, modifier = Modifier.weight(1f))
                            AttributeCard(
                                label = "Ukuran",
                                value = pet.sizeCategory.replaceFirstChar { it.uppercase() },
                                modifier = Modifier.weight(1f)
                            )
                            AttributeCard(
                                label = "Aktivitas",
                                value = pet.activityLevel.replaceFirstChar { it.uppercase() },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "Kesehatan & Perawatan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SoftCream)
                                .padding(14.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HealthPill(label = "Vaksin", done = pet.vaccinationStatus)
                                HealthPill(label = "Steril", done = pet.sterilizationStatus)
                            }
                            if (!pet.healthStatus.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Kondisi: ${pet.healthStatus}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (!pet.temperament.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = "Sifat & Karakter",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = pet.temperament!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        pet.owner?.let { owner ->
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = "Pemberi Anabul",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, BorderSoft)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryLightColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = PrimaryColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = owner.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (owner.role == "pet_owner") "Pemilik / Shelter" else "Member Anifectus",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Normal,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = PrimaryColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = SecondaryColor
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(19.dp),
            tint = tint
        )
    }
}

@Composable
private fun AttributeCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HealthPill(label: String, done: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (done) StatusSuccessLight else Color.White)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.Info,
            contentDescription = null,
            tint = if (done) StatusSuccessDark else TextTertiary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$label: ${if (done) "Sudah" else "Belum"}",
            style = MaterialTheme.typography.labelSmall,
            color = if (done) StatusSuccessDark else TextSecondary
        )
    }
}

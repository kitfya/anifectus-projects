package com.gagalimo.anifectus.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.StatusBadge
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.PrimaryLightColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.StatusDanger
import com.gagalimo.anifectus.ui.theme.StatusWarning
import com.gagalimo.anifectus.ui.theme.StatusWarningDark
import com.gagalimo.anifectus.ui.theme.StatusWarningLight
import com.gagalimo.anifectus.ui.theme.TextSecondary
import com.gagalimo.anifectus.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    authRepository: AuthRepository,
    onNavigateToUploadVerification: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToMyAnimals: () -> Unit,
    onNavigateToSpk: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var currentBaseUrl by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        authRepository.fetchCurrentUser()
        currentBaseUrl = authRepository.tokenManager.getBaseUrl()
    }

    val user = currentUser

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Profil",
                subtitle = "Kelola identitas dan akun adopsi",
                actions = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onNavigateToNotifications),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = TextSecondary,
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
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(PrimaryLightColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = PrimaryColor,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = user?.name ?: "Pengguna Anifectus",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = user?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(status = user?.role ?: "adopter")
                    StatusBadge(status = user?.verificationStatus ?: "pending")
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onNavigateToEditProfile,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BorderSoft),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profil", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (user?.verificationStatus != "verified") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StatusWarningLight)
                        .clickable(onClick = onNavigateToUploadVerification)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = StatusWarningDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Verifikasi Akun Diperlukan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Unggah KTP untuk mengajukan adopsi atau mengunggah anabul.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusWarningDark
                        )
                        if (user?.verificationStatus == "rejected" && !user?.verificationNotes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Catatan admin: ${user?.verificationNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusDanger
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = StatusWarningDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            MenuSection(title = "Akun") {
                ProfileMenuItem(
                    icon = Icons.Default.Edit,
                    title = "Ubah Profil",
                    subtitle = "Perbarui nama dan nomor WhatsApp",
                    onClick = onNavigateToEditProfile
                )
                MenuDivider()
                ProfileMenuItem(
                    icon = Icons.Default.Lock,
                    title = "Ubah Kata Sandi",
                    subtitle = "Perbarui keamanan akun Anda",
                    onClick = { showPasswordDialog = true }
                )
                MenuDivider()
                ProfileMenuItem(
                    icon = Icons.Default.Settings,
                    title = "Alamat Server API",
                    subtitle = currentBaseUrl,
                    onClick = { showServerDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            MenuSection(title = "Aktivitas") {
                if (user?.role == "pet_owner") {
                    ProfileMenuItem(
                        icon = Icons.Default.Pets,
                        title = "Anabul Saya",
                        subtitle = "Kelola anabul yang Anda unggah",
                        onClick = onNavigateToMyAnimals
                    )
                    MenuDivider()
                    ProfileMenuItem(
                        icon = Icons.Default.AutoAwesome,
                        title = "Rekomendasi Match Paw",
                        subtitle = "Cari anabul yang cocok denganmu",
                        onClick = onNavigateToSpk
                    )
                } else {
                    ProfileMenuItem(
                        icon = Icons.Default.Favorite,
                        title = "Anabul Favorit",
                        subtitle = "Anabul yang Anda simpan",
                        onClick = onNavigateToFavorites
                    )
                }
                MenuDivider()
                ProfileMenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifikasi",
                    subtitle = "Riwayat pembaruan status adopsi",
                    onClick = onNavigateToNotifications
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            MenuSection(title = "Lainnya") {
                ProfileMenuItem(
                    icon = Icons.Default.Info,
                    title = "Tentang Anifectus",
                    subtitle = "Informasi platform dan versi aplikasi",
                    onClick = onNavigateToAbout
                )
                MenuDivider()
                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    title = "Bantuan & Panduan",
                    subtitle = "Pertanyaan umum seputar adopsi",
                    onClick = onNavigateToHelp
                )
                MenuDivider()
                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Keluar dari Akun",
                    subtitle = "Akhiri sesi login saat ini",
                    textColor = StatusDanger,
                    onClick = { showLogoutDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = { Text("Konfirmasi Keluar", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Apakah Anda yakin ingin keluar dari aplikasi Anifectus?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        scope.launch {
                            authRepository.logout()
                            onLogout()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger)
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (showPasswordDialog) {
        var currentPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var passError by remember { mutableStateOf<String?>(null) }
        var isUpdating by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = { Text("Ubah Kata Sandi", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column {
                    if (passError != null) {
                        Text(passError!!, color = StatusDanger, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    CustomTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = "Kata Sandi Saat Ini",
                        placeholder = "••••••••",
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CustomTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = "Kata Sandi Baru",
                        placeholder = "Minimal 8 karakter",
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CustomTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = "Ulangi Kata Sandi Baru",
                        placeholder = "••••••••",
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPass.isBlank() || newPass.isBlank() || confirmPass.isBlank()) {
                            passError = "Harap isi semua kolom."
                            return@Button
                        }
                        if (newPass != confirmPass) {
                            passError = "Konfirmasi kata sandi tidak cocok."
                            return@Button
                        }
                        isUpdating = true
                        scope.launch {
                            val res = authRepository.changePassword(currentPass, newPass, confirmPass)
                            isUpdating = false
                            res.fold(
                                onSuccess = { showPasswordDialog = false },
                                onFailure = { passError = it.message }
                            )
                        }
                    },
                    enabled = !isUpdating,
                    shape = CircleShape
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (showServerDialog) {
        var tempUrl by remember { mutableStateOf(currentBaseUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = { Text("Ganti Host Server API", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column {
                    Text(
                        "Sesuaikan alamat server backend:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CustomTextField(
                        value = tempUrl,
                        onValueChange = { tempUrl = it },
                        label = "Base URL API"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            authRepository.tokenManager.setBaseUrl(tempUrl)
                            com.gagalimo.anifectus.data.api.ApiClient.resetService()
                            currentBaseUrl = tempUrl
                            showServerDialog = false
                        }
                    },
                    shape = CircleShape
                ) {
                    Text("Terapkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MenuSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = TextTertiary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BorderSoft.copy(alpha = 0.8f))
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        color = BorderSoft.copy(alpha = 0.7f),
        thickness = 1.dp,
        modifier = Modifier.padding(start = 62.dp)
    )
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isDanger = textColor != MaterialTheme.colorScheme.onSurface
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (isDanger) StatusDanger.copy(alpha = 0.08f) else SoftCream),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDanger) textColor else PrimaryColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TextTertiary,
                maxLines = 1
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = BorderSoft,
            modifier = Modifier.size(12.dp)
        )
    }
}

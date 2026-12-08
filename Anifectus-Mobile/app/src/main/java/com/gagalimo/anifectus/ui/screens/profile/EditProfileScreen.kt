package com.gagalimo.anifectus.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.StatusDangerLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    authRepository: AuthRepository,
    onNavigateBack: () -> Unit
) {
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        authRepository.fetchCurrentUser()
    }

    LaunchedEffect(currentUser) {
        if (!initialized && currentUser != null) {
            name = currentUser?.name.orEmpty()
            phone = currentUser?.phone.orEmpty()
            initialized = true
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Ubah Profil",
                subtitle = "Perbarui data dirimu",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = StatusDangerLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Lengkap *",
                placeholder = "Nama sesuai identitas"
            )

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Nomor WhatsApp",
                placeholder = "08xxxxxxxxxx",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Email dan peran akun tidak dapat diubah dari aplikasi.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Simpan Perubahan",
                isLoading = isSaving,
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Nama lengkap wajib diisi."
                        return@PrimaryButton
                    }
                    if (phone.length > 20) {
                        errorMessage = "Nomor WhatsApp maksimal 20 karakter."
                        return@PrimaryButton
                    }
                    isSaving = true
                    errorMessage = null
                    scope.launch {
                        val result = authRepository.updateProfile(
                            name = name.trim(),
                            phone = phone.trim().ifBlank { null }
                        )
                        isSaving = false
                        result.fold(
                            onSuccess = { onNavigateBack() },
                            onFailure = { errorMessage = it.message ?: "Gagal memperbarui profil" }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

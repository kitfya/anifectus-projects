package com.gagalimo.anifectus.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.CustomTextField
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadVerificationScreen(
    authRepository: AuthRepository,
    onSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var documentType by remember { mutableStateOf("ktp") }
    var documentNumber by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Verifikasi Identitas",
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryColor)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sesuai regulasi UU Perlindungan Data Pribadi (UU PDP), identitas pengguna diverifikasi secara terenkripsi untuk mencegah penipuan dan penelantaran hewan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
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

            Text("Jenis Dokumen Identitas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ktp" to "KTP", "sim" to "SIM", "passport" to "Paspor").forEach { (valKey, label) ->
                    FilterChip(
                        selected = documentType == valKey,
                        onClick = { documentType = valKey },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryColor,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = documentNumber,
                onValueChange = { documentNumber = it },
                label = "Nomor Identitas (NIK / No. Dokumen) *",
                placeholder = "16 digit NIK...",
                leadingIcon = Icons.Default.CreditCard
            )

            Spacer(modifier = Modifier.height(20.dp))

            // File Upload Section Placeholder
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Foto Kartu Identitas Terlampir", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text("Format JPEG/PNG, maks 5 MB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Kirim Dokumen Verifikasi",
                isLoading = isUploading,
                onClick = {
                    if (documentNumber.isBlank()) {
                        errorMessage = "Nomor identitas wajib diisi."
                        return@PrimaryButton
                    }
                    isUploading = true
                    errorMessage = null
                    scope.launch {
                        val dummyDoc = File.createTempFile("id_doc", ".jpg")
                        dummyDoc.writeBytes(ByteArray(100))

                        val res = authRepository.uploadVerificationDocument(
                            type = documentType,
                            number = documentNumber.trim(),
                            file = dummyDoc
                        )
                        isUploading = false
                        res.fold(
                            onSuccess = { showSuccessDialog = true },
                            onFailure = { errorMessage = it.message ?: "Gagal mengirim dokumen" }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(48.dp)) },
            title = { Text("Dokumen Berhasil Dikirim") },
            text = { Text("Dokumen identitas Anda sedang ditinjau oleh Admin. Anda akan menerima notifikasi setelah akun terverifikasi.") },
            confirmButton = {
                Button(onClick = {
                    showSuccessDialog = false
                    onSuccess()
                }) {
                    Text("Selesai")
                }
            }
        )
    }
}

package com.gagalimo.anifectus.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gagalimo.anifectus.data.repository.AuthRepository
import com.gagalimo.anifectus.ui.components.AnifectusChip
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.components.PrimaryButton
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.SoftCream
import com.gagalimo.anifectus.ui.theme.StatusDangerLight
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadVerificationScreen(
    authRepository: AuthRepository,
    onSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var documentType by remember { mutableStateOf("identity_card") }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var documentUri by remember { mutableStateOf<Uri?>(null) }
    var documentFile by remember { mutableStateOf<File?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            documentUri = uri
            documentFile = runCatching {
                val file = File.createTempFile("verification_doc", ".jpg", context.cacheDir)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                file
            }.getOrNull()
        }
    }

    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Verifikasi Identitas",
                subtitle = "Unggah dokumen untuk verifikasi akun",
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
                colors = CardDefaults.cardColors(containerColor = SoftCream),
                shape = RoundedCornerShape(16.dp)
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

            Text("Jenis Dokumen Identitas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "identity_card" to "KTP / SIM",
                    "house_photo" to "Foto Rumah",
                    "other" to "Lainnya"
                ).forEach { (valKey, label) ->
                    AnifectusChip(
                        text = label,
                        selected = documentType == valKey,
                        onClick = { documentType = valKey }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        documentPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, com.gagalimo.anifectus.ui.theme.BorderSoft)
            ) {
                if (documentUri != null) {
                    AsyncImage(
                        model = documentUri,
                        contentDescription = "Dokumen identitas",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = PrimaryColor, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pilih Foto Dokumen", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Format JPEG/PNG, maks 5 MB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Kirim Dokumen Verifikasi",
                isLoading = isUploading,
                onClick = {
                    val file = documentFile
                    if (file == null) {
                        errorMessage = "Pilih foto dokumen identitas terlebih dahulu."
                        return@PrimaryButton
                    }
                    isUploading = true
                    errorMessage = null
                    scope.launch {
                        val res = authRepository.uploadVerificationDocument(
                            type = documentType,
                            number = "",
                            file = file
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

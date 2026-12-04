package com.gagalimo.anifectus.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.ui.components.AnifectusTopBar
import com.gagalimo.anifectus.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            AnifectusTopBar(
                title = "Tentang Anifectus",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Anifectus", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = PrimaryColor)
            Text("Versi 1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Anifectus adalah platform digital yang memfasilitasi proses adopsi hewan peliharaan secara aman, terverifikasi, dan transparan antara Pemilik Hewan (Pet Owner) dan Calon Adopter.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("Prinsip Utama", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("• Non-Komersial: Seluruh proses adopsi murni tanpa transaksi jual beli.\n• Verifikasi Komunitas: Akun diverifikasi admin untuk keamanan.\n• Transparansi Kesehatan: Riwayat medis & konfirmasi vaksinasi jelas.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

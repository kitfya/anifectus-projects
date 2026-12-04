package com.gagalimo.anifectus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gagalimo.anifectus.ui.theme.StatusDanger
import com.gagalimo.anifectus.ui.theme.StatusInfo
import com.gagalimo.anifectus.ui.theme.StatusSuccess
import com.gagalimo.anifectus.ui.theme.StatusWarning

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (label, bgColor, textColor) = when (status.lowercase()) {
        "approved", "verified", "completed", "confirmed" -> Triple(
            when (status.lowercase()) {
                "approved" -> "Disetujui"
                "verified" -> "Terverifikasi"
                "completed" -> "Selesai"
                "confirmed" -> "Terkonfirmasi"
                else -> status
            },
            StatusSuccess.copy(alpha = 0.15f),
            StatusSuccess
        )
        "pending", "in_progress" -> Triple(
            when (status.lowercase()) {
                "pending" -> "Menunggu"
                "in_progress" -> "Diproses"
                else -> status
            },
            StatusWarning.copy(alpha = 0.15f),
            StatusWarning
        )
        "rejected", "cancelled" -> Triple(
            when (status.lowercase()) {
                "rejected" -> "Ditolak"
                "cancelled" -> "Dibatalkan"
                else -> status
            },
            StatusDanger.copy(alpha = 0.15f),
            StatusDanger
        )
        "available" -> Triple("Siap Adopsi", StatusSuccess.copy(alpha = 0.15f), StatusSuccess)
        "reserved" -> Triple("Dipesan", StatusInfo.copy(alpha = 0.15f), StatusInfo)
        "adopted" -> Triple("Diadopsi", Color.Gray.copy(alpha = 0.15f), Color.DarkGray)
        "pet_owner" -> Triple("Pemilik Hewan", StatusInfo.copy(alpha = 0.15f), StatusInfo)
        "adopter" -> Triple("Adopter", StatusInfo.copy(alpha = 0.15f), StatusInfo)
        else -> Triple(status, StatusInfo.copy(alpha = 0.15f), StatusInfo)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

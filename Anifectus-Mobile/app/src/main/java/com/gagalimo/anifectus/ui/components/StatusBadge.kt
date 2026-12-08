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
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.StatusDanger
import com.gagalimo.anifectus.ui.theme.StatusDangerLight
import com.gagalimo.anifectus.ui.theme.StatusInfo
import com.gagalimo.anifectus.ui.theme.StatusInfoLight
import com.gagalimo.anifectus.ui.theme.StatusSuccessDark
import com.gagalimo.anifectus.ui.theme.StatusSuccessLight
import com.gagalimo.anifectus.ui.theme.StatusWarningDark
import com.gagalimo.anifectus.ui.theme.StatusWarningLight
import com.gagalimo.anifectus.ui.theme.TextSecondary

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
            StatusSuccessLight,
            StatusSuccessDark
        )
        "pending", "in_progress" -> Triple(
            when (status.lowercase()) {
                "pending" -> "Menunggu"
                "in_progress" -> "Diproses"
                else -> status
            },
            StatusWarningLight,
            StatusWarningDark
        )
        "rejected", "cancelled" -> Triple(
            when (status.lowercase()) {
                "rejected" -> "Ditolak"
                "cancelled" -> "Dibatalkan"
                else -> status
            },
            StatusDangerLight,
            StatusDanger
        )
        "available" -> Triple("Siap Adopsi", StatusSuccessLight, StatusSuccessDark)
        "reserved" -> Triple("Dipesan", StatusWarningLight, StatusWarningDark)
        "adopted" -> Triple("Diadopsi", BorderSoft, TextSecondary)
        "pet_owner" -> Triple("Pemilik Hewan", StatusInfoLight, StatusInfo)
        "adopter" -> Triple("Adopter", StatusInfoLight, StatusInfo)
        else -> Triple(status, StatusInfoLight, StatusInfo)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

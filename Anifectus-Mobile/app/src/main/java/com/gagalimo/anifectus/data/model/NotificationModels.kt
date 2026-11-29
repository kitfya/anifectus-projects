package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("body") val body: String = "",
    @SerializedName("reference_type") val referenceType: String? = null,
    @SerializedName("reference_id") val referenceId: Int? = null,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("sent_at") val sentAt: String? = null
)

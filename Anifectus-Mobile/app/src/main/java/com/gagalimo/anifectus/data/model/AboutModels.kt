package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class AboutDto(
    @SerializedName("name") val name: String = "Anifectus",
    @SerializedName("tagline") val tagline: String = "",
    @SerializedName("version") val version: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("principles") val principles: Map<String, String>? = null,
    @SerializedName("contact") val contact: Map<String, String>? = null,
    @SerializedName("faq") val faq: List<FaqDto> = emptyList()
)

data class FaqDto(
    @SerializedName("question") val question: String = "",
    @SerializedName("answer") val answer: String = ""
)

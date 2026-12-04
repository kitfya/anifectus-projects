package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class SpkPreferenceRequest(
    @SerializedName("species") val species: String? = null,
    @SerializedName("breed") val breed: String? = null,
    @SerializedName("age_min") val ageMin: Int? = null,
    @SerializedName("age_max") val ageMax: Int? = null,
    @SerializedName("size_category") val sizeCategory: String? = null,
    @SerializedName("activity_level") val activityLevel: String? = null,
    @SerializedName("location_city") val locationCity: String? = null,
    @SerializedName("ai") val ai: Boolean? = null
)

data class SpkResult(
    val animals: List<AnimalDto>,
    val insight: String?
)

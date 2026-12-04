package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class AnimalDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("species") val species: String = "",
    @SerializedName("breed") val breed: String = "",
    @SerializedName("age_months") val ageMonths: Int = 0,
    @SerializedName("gender") val gender: String = "male",
    @SerializedName("size_category") val sizeCategory: String = "medium",
    @SerializedName("activity_level") val activityLevel: String = "medium",
    @SerializedName("health_status") val healthStatus: String? = null,
    @SerializedName("vaccination_status") val vaccinationStatus: Boolean = false,
    @SerializedName("sterilization_status") val sterilizationStatus: Boolean = false,
    @SerializedName("temperament") val temperament: String? = null,
    @SerializedName("description") val description: String = "",
    @SerializedName("location_city") val locationCity: String = "",
    @SerializedName("moderation_status") val moderationStatus: String = "pending",
    @SerializedName("adoption_status") val adoptionStatus: String = "available",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("owner") val owner: UserSummaryDto? = null,
    @SerializedName("photos") val photos: List<AnimalPhotoDto> = emptyList(),
    @SerializedName("score") val score: Double? = null
) {
    val primaryPhotoUrl: String?
        get() = photos.firstOrNull { it.isPrimary }?.url ?: photos.firstOrNull()?.url

    val formattedAge: String
        get() = if (ageMonths < 12) {
            "$ageMonths Bulan"
        } else {
            val years = ageMonths / 12
            val months = ageMonths % 12
            if (months > 0) "$years Thn $months Bln" else "$years Tahun"
        }

    val displayGender: String
        get() = when (gender.lowercase()) {
            "male", "jantan" -> "Jantan"
            "female", "betina" -> "Betina"
            else -> gender
        }

    val displaySpecies: String
        get() = when (species.lowercase()) {
            "dog", "anjing" -> "Anjing"
            "cat", "kucing" -> "Kucing"
            "rabbit", "kelinci" -> "Kelinci"
            "bird", "burung" -> "Burung"
            else -> species.replaceFirstChar { it.uppercase() }
        }
}

data class AnimalPhotoDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("url") val url: String = "",
    @SerializedName("is_primary") val isPrimary: Boolean = false,
    @SerializedName("sort_order") val sortOrder: Int = 0
)

data class FavoriteItemDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("animal_id") val animalId: Int = 0,
    @SerializedName("animal") val animal: AnimalDto? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AnimalFilter(
    val query: String = "",
    val species: String? = null,
    val breed: String? = null,
    val gender: String? = null,
    val sizeCategory: String? = null,
    val activityLevel: String? = null,
    val locationCity: String? = null,
    val ageMin: Int? = null,
    val ageMax: Int? = null,
    val sort: String = "newest"
)

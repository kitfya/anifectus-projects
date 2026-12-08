package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class ForumThreadDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("body") val body: String = "",
    @SerializedName("category") val category: String = "umum",
    @SerializedName("animal_id") val animalId: Int? = null,
    @SerializedName("animal") val animal: AnimalDto? = null,
    @SerializedName("author") val author: UserSummaryDto? = null,
    @SerializedName("comments_count") val commentsCount: Int = 0,
    @SerializedName("comments") val comments: List<ForumCommentDto> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
) {
    val categoryLabel: String
        get() = when (category) {
            "adopsi" -> "Adopsi"
            "kesehatan" -> "Kesehatan"
            "tips" -> "Tips"
            else -> "Umum"
        }

    val preview: String
        get() = body.replace("\n", " ").take(140)
}

data class ForumCommentDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("body") val body: String = "",
    @SerializedName("author") val author: UserSummaryDto? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class CreateForumThreadRequest(
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("category") val category: String = "umum",
    @SerializedName("animal_id") val animalId: Int? = null
)

data class CreateForumCommentRequest(
    @SerializedName("body") val body: String
)

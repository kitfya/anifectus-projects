package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("data") val data: T? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("meta") val meta: Map<String, Any?>? = null
)

data class ApiCollectionResponse<T>(
    @SerializedName("data") val data: List<T> = emptyList(),
    @SerializedName("links") val links: PaginationLinks? = null,
    @SerializedName("meta") val meta: PaginationMeta? = null
)

data class PaginationLinks(
    @SerializedName("first") val first: String? = null,
    @SerializedName("last") val last: String? = null,
    @SerializedName("prev") val prev: String? = null,
    @SerializedName("next") val next: String? = null
)

data class PaginationMeta(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("from") val from: Int? = null,
    @SerializedName("last_page") val lastPage: Int = 1,
    @SerializedName("per_page") val perPage: Int = 15,
    @SerializedName("to") val to: Int? = null,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("suggestion") val suggestion: String? = null,
    @SerializedName("ai_insight") val aiInsight: String? = null
)

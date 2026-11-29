package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.SpkPreferenceRequest

class SpkRepository(context: Context) {

    private val api = ApiClient.getService(context)

    suspend fun getRecommendations(request: SpkPreferenceRequest): Result<List<AnimalDto>> {
        return try {
            val response = api.getSpkRecommendations(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Gagal mendapatkan rekomendasi SPK"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

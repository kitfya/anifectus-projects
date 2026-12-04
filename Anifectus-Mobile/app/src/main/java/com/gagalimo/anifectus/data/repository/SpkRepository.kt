package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.SpkPreferenceRequest
import com.gagalimo.anifectus.data.model.SpkResult

class SpkRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getRecommendations(request: SpkPreferenceRequest): Result<SpkResult> {
        return try {
            val response = api.getSpkRecommendations(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(SpkResult(body.data, body.meta?.aiInsight))
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mendapatkan rekomendasi SPK")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.AboutDto

class AboutRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getAbout(): Result<AboutDto> {
        return try {
            val response = api.getAbout()
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memuat informasi aplikasi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

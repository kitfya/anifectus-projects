package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.model.FavoriteItemDto

class FavoriteRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getFavorites(): Result<List<FavoriteItemDto>> {
        return try {
            val response = api.getFavorites()
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal memuat daftar favorit"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFavorite(animalId: Int): Result<FavoriteItemDto> {
        return try {
            val response = api.addFavorite(mapOf("animal_id" to animalId))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal menambahkan ke favorit"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(favoriteId: Int): Result<Unit> {
        return try {
            val response = api.removeFavorite(favoriteId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus dari favorit"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

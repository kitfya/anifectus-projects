package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.model.ApiCollectionResponse
import com.gagalimo.anifectus.data.model.NotificationDto

class NotificationRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getNotifications(page: Int = 1): Result<ApiCollectionResponse<NotificationDto>> {
        return try {
            val response = api.getNotifications(page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat notifikasi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAsRead(id: Int): Result<NotificationDto> {
        return try {
            val response = api.markNotificationAsRead(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal memperbarui notifikasi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAllAsRead(): Result<Unit> {
        return try {
            val response = api.markAllNotificationsAsRead()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menandai semua notifikasi dibaca"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

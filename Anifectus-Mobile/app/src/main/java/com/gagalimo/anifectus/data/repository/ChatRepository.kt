package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.ApiCollectionResponse
import com.gagalimo.anifectus.data.model.ChatMessageDto
import com.gagalimo.anifectus.data.model.ConversationDto
import com.gagalimo.anifectus.data.model.SendMessageRequest

class ChatRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getConversations(): Result<List<ConversationDto>> {
        return try {
            val response = api.getConversations()
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal memuat percakapan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMessages(userId: Int, page: Int = 1): Result<ApiCollectionResponse<ChatMessageDto>> {
        return try {
            val response = api.getMessages(userId = userId, page = page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat pesan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(receiverId: Int, text: String, animalId: Int? = null): Result<ChatMessageDto> {
        return try {
            val response = api.sendMessage(SendMessageRequest(receiverId, text, animalId))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengirim pesan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

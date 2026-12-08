package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.ApiCollectionResponse
import com.gagalimo.anifectus.data.model.CreateForumCommentRequest
import com.gagalimo.anifectus.data.model.CreateForumThreadRequest
import com.gagalimo.anifectus.data.model.ForumCommentDto
import com.gagalimo.anifectus.data.model.ForumThreadDto

class ForumRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getThreads(
        query: String? = null,
        category: String? = null,
        page: Int = 1
    ): Result<ApiCollectionResponse<ForumThreadDto>> {
        return try {
            val response = api.getForumThreads(query = query, category = category, page = page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memuat forum")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getThread(id: Int): Result<ForumThreadDto> {
        return try {
            val response = api.getForumThread(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Diskusi tidak ditemukan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createThread(request: CreateForumThreadRequest): Result<ForumThreadDto> {
        return try {
            val response = api.createForumThread(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal membuat diskusi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(threadId: Int, body: String): Result<ForumCommentDto> {
        return try {
            val response = api.createForumComment(threadId, CreateForumCommentRequest(body))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengirim balasan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

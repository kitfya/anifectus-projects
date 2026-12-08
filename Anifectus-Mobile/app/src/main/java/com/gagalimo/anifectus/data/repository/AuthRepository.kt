package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.local.TokenManager
import com.gagalimo.anifectus.data.model.*
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AuthRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)
    val tokenManager = TokenManager(context)

    val currentUser: Flow<UserDto?> = tokenManager.userFlow
    val currentToken: Flow<String?> = tokenManager.tokenFlow

    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                tokenManager.saveAuth(authData.token, authData.user)
                Result.success(authData.user)
            } else {
                val errorMsg = response.errorMessage("Email atau password salah.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = api.forgotPassword(mapOf("email" to email))
            if (response.isSuccessful) {
                Result.success(
                    response.body()?.message
                        ?: "Jika email terdaftar, tautan reset kata sandi telah dikirim."
                )
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengirim tautan reset kata sandi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<UserDto> {
        return try {
            val response = api.register(request)
            if (response.isSuccessful && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                tokenManager.saveAuth(authData.token, authData.user)
                Result.success(authData.user)
            } else {
                val errorMsg = response.errorMessage("Pendaftaran gagal.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchCurrentUser(): Result<UserDto> {
        return try {
            val response = api.me()
            if (response.isSuccessful && response.body()?.data != null) {
                val user = response.body()!!.data!!
                tokenManager.updateUserData(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Gagal mengambil profil"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(name: String, phone: String?): Result<UserDto> {
        return try {
            val response = api.updateProfile(UpdateProfileRequest(name, phone))
            if (response.isSuccessful && response.body()?.data != null) {
                val user = response.body()!!.data!!
                tokenManager.updateUserData(user)
                Result.success(user)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memperbarui profil")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(current: String, newPass: String, confirm: String): Result<String> {
        return try {
            val response = api.updatePassword(ChangePasswordRequest(current, newPass, confirm))
            if (response.isSuccessful) {
                Result.success("Kata sandi berhasil diperbarui")
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengubah kata sandi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadVerificationDocument(type: String, number: String, file: File): Result<Unit> {
        return try {
            val typePart = type.toRequestBody("text/plain".toMediaTypeOrNull())
            val numberPart = number.toRequestBody("text/plain".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData(
                "file",
                file.name,
                file.asRequestBody("image/*".toMediaTypeOrNull())
            )

            val response = api.uploadVerificationDocument(typePart, numberPart, filePart)
            if (response.isSuccessful) {
                fetchCurrentUser() // refresh user status
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengunggah dokumen")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            api.logout()
            tokenManager.clearAuth()
            Result.success(Unit)
        } catch (e: Exception) {
            tokenManager.clearAuth()
            Result.success(Unit)
        }
    }
}

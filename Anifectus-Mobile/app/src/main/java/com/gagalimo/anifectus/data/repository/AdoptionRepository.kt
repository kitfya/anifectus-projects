package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AdoptionRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getApplications(type: String? = null, page: Int = 1): Result<ApiCollectionResponse<AdoptionApplicationDto>> {
        return try {
            val response = api.getAdoptionApplications(type = type, page = page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memuat daftar adopsi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getApplicationDetail(id: Int): Result<AdoptionApplicationDto> {
        return try {
            val response = api.getAdoptionApplicationDetail(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Detail pengajuan adopsi tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitApplication(
        animalId: Int,
        reason: String,
        livingEnvironment: String,
        experienceLevel: String,
        documentFile: File?
    ): Result<AdoptionApplicationDto> {
        return try {
            val textPlain = "text/plain".toMediaTypeOrNull()

            val docPart = documentFile?.let {
                val req = it.asRequestBody("application/pdf,image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("supporting_document", it.name, req)
            }

            val response = api.submitAdoptionApplication(
                animalId = animalId.toString().toRequestBody(textPlain),
                reason = reason.toRequestBody(textPlain),
                livingEnvironment = livingEnvironment.toRequestBody(textPlain),
                experienceLevel = experienceLevel.toRequestBody(textPlain),
                supportingDocument = docPart
            )

            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengirimkan pengajuan adopsi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun decideApplication(id: Int, decision: String, ownerNotes: String?): Result<AdoptionApplicationDto> {
        return try {
            val response = api.decideApplication(id, DecideApplicationRequest(decision, ownerNotes))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memproses keputusan adopsi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadVaccinationProof(
        applicationId: Int,
        date: String,
        notes: String?,
        photoFile: File
    ): Result<VaccinationProofDto> {
        return try {
            val textPlain = "text/plain".toMediaTypeOrNull()
            val photoPart = MultipartBody.Part.createFormData(
                "proof_photo",
                photoFile.name,
                photoFile.asRequestBody("image/*".toMediaTypeOrNull())
            )

            val response = api.uploadVaccinationProof(
                id = applicationId,
                vaccinationDate = date.toRequestBody(textPlain),
                vaccineNotes = notes?.toRequestBody(textPlain),
                proofPhoto = photoPart
            )

            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengunggah bukti vaksinasi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmVaccinationProof(proofId: Int, status: String, feedback: String?): Result<VaccinationProofDto> {
        return try {
            val response = api.confirmVaccinationProof(proofId, ConfirmVaccinationProofRequest(status, feedback))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal mengonfirmasi bukti vaksinasi")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHandover(id: Int, status: String, notes: String?): Result<AdoptionApplicationDto> {
        return try {
            val response = api.updateHandover(id, UpdateHandoverRequest(status, notes))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memperbarui status serah terima")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

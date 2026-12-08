package com.gagalimo.anifectus.data.repository

import android.content.Context
import com.gagalimo.anifectus.data.api.ApiClient
import com.gagalimo.anifectus.data.api.errorMessage
import com.gagalimo.anifectus.data.model.AnimalDto
import com.gagalimo.anifectus.data.model.AnimalFilter
import com.gagalimo.anifectus.data.model.ApiCollectionResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AnimalRepository(private val context: Context) {

    private val api get() = ApiClient.getService(context)

    suspend fun getAnimals(filter: AnimalFilter = AnimalFilter(), page: Int = 1): Result<ApiCollectionResponse<AnimalDto>> {
        return try {
            val response = api.getAnimals(
                query = filter.query.ifBlank { null },
                species = filter.species?.ifBlank { null },
                breed = filter.breed?.ifBlank { null },
                gender = filter.gender?.ifBlank { null },
                sizeCategory = filter.sizeCategory?.ifBlank { null },
                activityLevel = filter.activityLevel?.ifBlank { null },
                locationCity = filter.locationCity?.ifBlank { null },
                ageMin = filter.ageMin,
                ageMax = filter.ageMax,
                sort = filter.sort,
                page = page
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memuat katalog hewan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAnimalDetail(id: Int): Result<AnimalDto> {
        return try {
            val response = api.getAnimalDetail(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Hewan tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyAnimals(page: Int = 1): Result<ApiCollectionResponse<AnimalDto>> {
        return try {
            val response = api.getMyAnimals(page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat daftar hewan saya"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createAnimal(
        name: String,
        species: String,
        breed: String,
        ageMonths: Int,
        gender: String,
        sizeCategory: String,
        activityLevel: String,
        healthStatus: String?,
        vaccinationStatus: Boolean,
        sterilizationStatus: Boolean,
        temperament: String?,
        description: String,
        locationCity: String,
        photoFiles: List<File>
    ): Result<AnimalDto> {
        return try {
            val textPlain = "text/plain".toMediaTypeOrNull()

            val photoParts = photoFiles.mapIndexed { index, file ->
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("photos[$index]", file.name, requestFile)
            }

            val response = api.createAnimal(
                name = name.toRequestBody(textPlain),
                species = species.toRequestBody(textPlain),
                breed = breed.toRequestBody(textPlain),
                ageMonths = ageMonths.toString().toRequestBody(textPlain),
                gender = gender.toRequestBody(textPlain),
                sizeCategory = sizeCategory.toRequestBody(textPlain),
                activityLevel = activityLevel.toRequestBody(textPlain),
                healthStatus = healthStatus?.toRequestBody(textPlain),
                vaccinationStatus = (if (vaccinationStatus) "1" else "0").toRequestBody(textPlain),
                sterilizationStatus = (if (sterilizationStatus) "1" else "0").toRequestBody(textPlain),
                temperament = temperament?.toRequestBody(textPlain),
                description = description.toRequestBody(textPlain),
                locationCity = locationCity.toRequestBody(textPlain),
                photos = photoParts
            )

            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal menambahkan data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAnimal(
        id: Int,
        name: String,
        species: String,
        breed: String,
        ageMonths: Int,
        gender: String,
        sizeCategory: String,
        activityLevel: String,
        healthStatus: String,
        vaccinationStatus: Boolean,
        sterilizationStatus: Boolean,
        temperament: String?,
        description: String,
        locationCity: String
    ): Result<AnimalDto> {
        return try {
            val response = api.updateAnimal(
                id,
                mapOf(
                    "name" to name,
                    "species" to species,
                    "breed" to breed,
                    "age_months" to ageMonths,
                    "gender" to gender,
                    "size_category" to sizeCategory,
                    "activity_level" to activityLevel,
                    "health_status" to healthStatus,
                    "vaccination_status" to vaccinationStatus,
                    "sterilization_status" to sterilizationStatus,
                    "temperament" to (temperament ?: ""),
                    "description" to description,
                    "location_city" to locationCity
                )
            )

            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.errorMessage("Gagal memperbarui data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAnimal(id: Int): Result<Unit> {
        return try {
            val response = api.deleteAnimal(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus hewan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

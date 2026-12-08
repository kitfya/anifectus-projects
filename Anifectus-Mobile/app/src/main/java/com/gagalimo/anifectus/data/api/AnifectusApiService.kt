package com.gagalimo.anifectus.data.api

import com.gagalimo.anifectus.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface AnifectusApiService {

    // --- About ---
    @GET("about")
    suspend fun getAbout(): Response<ApiResponse<AboutDto>>

    // --- Authentication ---
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: Map<String, String>): Response<ApiResponse<Map<String, String>>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    @PATCH("auth/password")
    suspend fun updatePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Map<String, String>>>

    // --- Profile ---
    @PATCH("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @Multipart
    @POST("profile/verification-documents")
    suspend fun uploadVerificationDocument(
        @Part("document_type") documentType: RequestBody,
        @Part("document_number") documentNumber: RequestBody,
        @Part documentFile: MultipartBody.Part
    ): Response<ApiResponse<Map<String, Any>>>

    // --- Animals ---
    @GET("animals")
    suspend fun getAnimals(
        @Query("q") query: String? = null,
        @Query("species") species: String? = null,
        @Query("breed") breed: String? = null,
        @Query("gender") gender: String? = null,
        @Query("size_category") sizeCategory: String? = null,
        @Query("activity_level") activityLevel: String? = null,
        @Query("location_city") locationCity: String? = null,
        @Query("age_min") ageMin: Int? = null,
        @Query("age_max") ageMax: Int? = null,
        @Query("sort") sort: String? = "newest",
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 15
    ): Response<ApiCollectionResponse<AnimalDto>>

    @GET("animals/{id}")
    suspend fun getAnimalDetail(@Path("id") id: Int): Response<ApiResponse<AnimalDto>>

    @GET("my/animals")
    suspend fun getMyAnimals(@Query("page") page: Int = 1): Response<ApiCollectionResponse<AnimalDto>>

    @Multipart
    @POST("animals")
    suspend fun createAnimal(
        @Part("name") name: RequestBody,
        @Part("species") species: RequestBody,
        @Part("breed") breed: RequestBody,
        @Part("age_months") ageMonths: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("size_category") sizeCategory: RequestBody,
        @Part("activity_level") activityLevel: RequestBody,
        @Part("health_status") healthStatus: RequestBody?,
        @Part("vaccination_status") vaccinationStatus: RequestBody?,
        @Part("sterilization_status") sterilizationStatus: RequestBody?,
        @Part("temperament") temperament: RequestBody?,
        @Part("description") description: RequestBody,
        @Part("location_city") locationCity: RequestBody,
        @Part photos: List<MultipartBody.Part>
    ): Response<ApiResponse<AnimalDto>>

    @PATCH("animals/{id}")
    suspend fun updateAnimal(
        @Path("id") id: Int,
        @Body body: Map<String, Any?>
    ): Response<ApiResponse<AnimalDto>>

    @DELETE("animals/{id}")
    suspend fun deleteAnimal(@Path("id") id: Int): Response<Unit>

    // --- Favorites ---
    @GET("favorites")
    suspend fun getFavorites(): Response<ApiResponse<List<FavoriteItemDto>>>

    @POST("favorites")
    suspend fun addFavorite(@Body body: Map<String, Int>): Response<ApiResponse<FavoriteItemDto>>

    @DELETE("favorites/{id}")
    suspend fun removeFavorite(@Path("id") id: Int): Response<Unit>

    // --- Adoption Applications ---
    @GET("adoption-applications")
    suspend fun getAdoptionApplications(
        @Query("type") type: String? = null,
        @Query("page") page: Int = 1
    ): Response<ApiCollectionResponse<AdoptionApplicationDto>>

    @GET("adoption-applications/{id}")
    suspend fun getAdoptionApplicationDetail(@Path("id") id: Int): Response<ApiResponse<AdoptionApplicationDto>>

    @Multipart
    @POST("adoption-applications")
    suspend fun submitAdoptionApplication(
        @Part("animal_id") animalId: RequestBody,
        @Part("reason_for_adoption") reason: RequestBody,
        @Part("living_environment") livingEnvironment: RequestBody,
        @Part("experience_level") experienceLevel: RequestBody,
        @Part supportingDocument: MultipartBody.Part?
    ): Response<ApiResponse<AdoptionApplicationDto>>

    @POST("adoption-applications/{id}/decision")
    suspend fun decideApplication(
        @Path("id") id: Int,
        @Body request: DecideApplicationRequest
    ): Response<ApiResponse<AdoptionApplicationDto>>

    @POST("adoption-applications/{id}/handover")
    suspend fun updateHandover(
        @Path("id") id: Int,
        @Body request: UpdateHandoverRequest
    ): Response<ApiResponse<AdoptionApplicationDto>>

    @Multipart
    @POST("adoption-applications/{id}/vaccination-proofs")
    suspend fun uploadVaccinationProof(
        @Path("id") id: Int,
        @Part("vaccination_date") vaccinationDate: RequestBody,
        @Part("vaccine_notes") vaccineNotes: RequestBody?,
        @Part proofPhoto: MultipartBody.Part
    ): Response<ApiResponse<VaccinationProofDto>>

    @POST("vaccination-proofs/{id}/confirm")
    suspend fun confirmVaccinationProof(
        @Path("id") id: Int,
        @Body request: ConfirmVaccinationProofRequest
    ): Response<ApiResponse<VaccinationProofDto>>

    // --- Forum ---
    @GET("forum/threads")
    suspend fun getForumThreads(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1
    ): Response<ApiCollectionResponse<ForumThreadDto>>

    @GET("forum/threads/{id}")
    suspend fun getForumThread(@Path("id") id: Int): Response<ApiResponse<ForumThreadDto>>

    @POST("forum/threads")
    suspend fun createForumThread(@Body request: CreateForumThreadRequest): Response<ApiResponse<ForumThreadDto>>

    @POST("forum/threads/{id}/comments")
    suspend fun createForumComment(
        @Path("id") id: Int,
        @Body request: CreateForumCommentRequest
    ): Response<ApiResponse<ForumCommentDto>>

    // --- SPK Recommendations ---
    @POST("spk/recommendations")
    suspend fun getSpkRecommendations(@Body request: SpkPreferenceRequest): Response<ApiCollectionResponse<AnimalDto>>

    // --- Notifications ---
    @GET("notifications")
    suspend fun getNotifications(@Query("page") page: Int = 1): Response<ApiCollectionResponse<NotificationDto>>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationAsRead(@Path("id") id: Int): Response<ApiResponse<NotificationDto>>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsAsRead(): Response<ApiResponse<Map<String, Any>>>

    // --- Device Tokens ---
    @POST("device-tokens")
    suspend fun registerDeviceToken(@Body body: Map<String, String>): Response<ApiResponse<Any>>
}

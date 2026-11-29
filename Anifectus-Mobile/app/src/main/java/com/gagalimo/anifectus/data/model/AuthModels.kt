package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("role") val role: String = "adopter",
    @SerializedName("preferred_locale") val preferredLocale: String? = "id",
    @SerializedName("is_email_verified") val isEmailVerified: Boolean = false,
    @SerializedName("email_verified_at") val emailVerifiedAt: String? = null,
    @SerializedName("verification_status") val verificationStatus: String = "pending",
    @SerializedName("verification_notes") val verificationNotes: String? = null,
    @SerializedName("verified_at") val verifiedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class UserSummaryDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("verification_status") val verificationStatus: String? = null
)

data class AuthData(
    @SerializedName("user") val user: UserDto,
    @SerializedName("token") val token: String
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("device_name") val deviceName: String = "android_mobile"
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("role") val role: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("preferred_locale") val preferredLocale: String? = "id"
)

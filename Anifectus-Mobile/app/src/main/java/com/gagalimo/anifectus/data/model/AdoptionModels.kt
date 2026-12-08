package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class AdoptionApplicationDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("animal_id") val animalId: Int = 0,
    @SerializedName("adopter_id") val adopterId: Int = 0,
    @SerializedName("reason_for_adoption") val reasonForAdoption: String = "",
    @SerializedName("living_environment") val livingEnvironment: String = "",
    @SerializedName("experience_level") val experienceLevel: String = "",
    @SerializedName("supporting_document_url") val supportingDocumentUrl: String? = null,
    @SerializedName("admin_verification_status") val adminVerificationStatus: String = "pending",
    @SerializedName("admin_notes") val adminNotes: String? = null,
    @SerializedName("verified_by_admin_id") val verifiedByAdminId: Int? = null,
    @SerializedName("owner_decision_status") val ownerDecisionStatus: String = "pending",
    @SerializedName("owner_notes") val ownerNotes: String? = null,
    @SerializedName("decided_at") val decidedAt: String? = null,
    @SerializedName("handover_status") val handoverStatus: String = "pending",
    @SerializedName("vaccination_proof_submitted_at") val vaccinationProofSubmittedAt: String? = null,
    @SerializedName("vaccination_proof_confirmed_at") val vaccinationProofConfirmedAt: String? = null,
    @SerializedName("handover_notes") val handoverNotes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("animal") val animal: AnimalDto? = null,
    @SerializedName("adopter") val adopter: UserSummaryDto? = null,
    @SerializedName("vaccination_proofs") val vaccinationProofs: List<VaccinationProofDto> = emptyList()
) {
    val statusDisplay: String
        get() = when {
            ownerDecisionStatus == "rejected" -> "Ditolak Pemilik"
            adminVerificationStatus == "rejected" -> "Ditolak Admin"
            handoverStatus == "completed" -> "Selesai (Telah Diadopsi)"
            vaccinationProofs.lastOrNull()?.adopterConfirmationStatus == "rejected" -> "Bukti Vaksin Ditolak"
            vaccinationProofConfirmedAt != null -> "Siap Serah Terima"
            vaccinationProofSubmittedAt != null -> "Bukti Vaksin Diunggah"
            ownerDecisionStatus == "approved" -> "Menunggu Vaksin"
            adminVerificationStatus == "verified" -> "Diverifikasi Admin"
            else -> "Menunggu Verifikasi"
        }

    val stepIndex: Int
        get() = when {
            handoverStatus == "completed" -> 5
            vaccinationProofConfirmedAt != null -> 4
            vaccinationProofSubmittedAt != null -> 3
            ownerDecisionStatus == "approved" -> 2
            adminVerificationStatus == "verified" -> 1
            else -> 0
        }
}

data class VaccinationProofDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("adoption_application_id") val adoptionApplicationId: Int = 0,
    @SerializedName("uploaded_by_owner_id") val uploadedByOwnerId: Int = 0,
    @SerializedName("proof_photo_url") val proofPhotoUrl: String = "",
    @SerializedName("vaccination_date") val vaccinationDate: String? = null,
    @SerializedName("vaccine_notes") val vaccineNotes: String? = null,
    @SerializedName("adopter_confirmation_status") val adopterConfirmationStatus: String = "pending",
    @SerializedName("adopter_feedback") val adopterFeedback: String? = null,
    @SerializedName("confirmed_at") val confirmedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class CreateAdoptionApplicationRequest(
    @SerializedName("animal_id") val animalId: Int,
    @SerializedName("reason_for_adoption") val reasonForAdoption: String,
    @SerializedName("living_environment") val livingEnvironment: String,
    @SerializedName("experience_level") val experienceLevel: String
)

data class DecideApplicationRequest(
    @SerializedName("decision") val decision: String, // "approved" or "rejected"
    @SerializedName("owner_notes") val ownerNotes: String? = null
)

data class ConfirmVaccinationProofRequest(
    @SerializedName("status") val status: String, // "confirmed" or "rejected"
    @SerializedName("adopter_feedback") val adopterFeedback: String? = null
)

data class UpdateHandoverRequest(
    @SerializedName("handover_status") val handoverStatus: String, // "completed", "in_progress", "cancelled"
    @SerializedName("handover_notes") val handoverNotes: String? = null
)

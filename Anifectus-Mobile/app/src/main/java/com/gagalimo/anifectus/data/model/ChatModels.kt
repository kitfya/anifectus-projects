package com.gagalimo.anifectus.data.model

import com.google.gson.annotations.SerializedName

data class ConversationDto(
    @SerializedName("user") val user: UserSummaryDto? = null,
    @SerializedName("last_message") val lastMessage: ChatMessageDto? = null,
    @SerializedName("unread_count") val unreadCount: Int = 0
)

data class ChatMessageDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("sender_id") val senderId: Int = 0,
    @SerializedName("receiver_id") val receiverId: Int = 0,
    @SerializedName("animal_id") val animalId: Int? = null,
    @SerializedName("message_text") val messageText: String = "",
    @SerializedName("delivery_status") val deliveryStatus: String = "sent",
    @SerializedName("sent_at") val sentAt: String? = null,
    @SerializedName("sender") val sender: UserSummaryDto? = null,
    @SerializedName("receiver") val receiver: UserSummaryDto? = null,
    @SerializedName("animal") val animal: AnimalDto? = null
)

data class SendMessageRequest(
    @SerializedName("receiver_id") val receiverId: Int,
    @SerializedName("message_text") val messageText: String,
    @SerializedName("animal_id") val animalId: Int? = null
)

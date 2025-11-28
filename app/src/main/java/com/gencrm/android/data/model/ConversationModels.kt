package com.gencrm.android.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Conversation(
    @Json(name = "_id") val _id: String?,
    @Json(name = "conversationId") val conversationId: String,
    @Json(name = "customerEmail") val customerEmail: String,
    @Json(name = "customerName") val customerName: String,
    @Json(name = "customerId") val customerId: String?,
    @Json(name = "channel") val channel: String? = "Chat",
    @Json(name = "priority") val priority: String? = "Normal",
    @Json(name = "status") val status: String? = "Open",
    @Json(name = "lastMessage") val lastMessage: String?,
    @Json(name = "lastActive") val lastActive: String?,
    @Json(name = "unreadCount") val unreadCount: Int? = 0
) {
    val customerInitials: String
        get() = customerName.split(" ")
            .take(2)
            .joinToString("") { if (it.isNotEmpty()) it.first().uppercase() else "" }
            .ifEmpty { customerEmail.firstOrNull()?.uppercase() ?: "?" }
}

@JsonClass(generateAdapter = true)
data class ConversationListResponse(
    @Json(name = "conversations") val conversations: List<Conversation>?,
    @Json(name = "total") val total: Int?,
    @Json(name = "page") val page: Int?,
    @Json(name = "limit") val limit: Int?
)

@JsonClass(generateAdapter = true)
data class CreateConversationRequest(
    @Json(name = "conversationId") val conversationId: String,
    @Json(name = "customerEmail") val customerEmail: String,
    @Json(name = "customerName") val customerName: String,
    @Json(name = "customerId") val customerId: String?,
    @Json(name = "channel") val channel: String? = "Chat",
    @Json(name = "priority") val priority: String? = "Normal",
    @Json(name = "status") val status: String? = "Open"
)

@JsonClass(generateAdapter = true)
data class Message(
    @Json(name = "_id") val _id: String?,
    @Json(name = "text") val text: String,
    @Json(name = "sender") val sender: String?,
    @Json(name = "senderType") val senderType: String?,
    @Json(name = "timestamp") val timestamp: String?
)

@JsonClass(generateAdapter = true)
data class MessageListResponse(
    @Json(name = "messages") val messages: List<Message>?,
    @Json(name = "total") val total: Int?
)

@JsonClass(generateAdapter = true)
data class SendMessageRequest(
    @Json(name = "text") val text: String,
    @Json(name = "senderType") val senderType: String? = "agent"
)


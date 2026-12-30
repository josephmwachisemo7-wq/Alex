package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class RemoteUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val profileImage: String = "",
    val preferences: Map<String, Any> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteQuote(
    @DocumentId val id: String = "",
    val text: String = "",
    val category: String = "",
    val author: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteCompliment(
    @DocumentId val id: String = "",
    val text: String = "",
    val category: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteConversationTip(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val examples: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class RemoteFavourite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val contentType: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userMessage: String = "",
    val alexResponse: String = "",
    val style: String = "Confident",
    val mode: String = "offline",
    @ServerTimestamp val timestamp: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RemoteDailyContent(
    @DocumentId val id: String = "",
    val date: String = "",
    val dailyQuote: String = "",
    val dailyCompliment: String = "",
    val dailyTip: String = ""
)

@Keep
@IgnoreExtraProperties
data class RemoteAppSettings(
    @DocumentId val id: String = "",
    val version: String = "1.0.0",
    val maintenanceMode: Boolean = false,
    val announcement: String = "",
    val minimumSupportedVersion: String = "1.0.0"
)

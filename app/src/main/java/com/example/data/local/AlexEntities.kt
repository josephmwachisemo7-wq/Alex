package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: String,
    val text: String,
    val category: String,
    val author: String,
    val isFavourite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "compliments")
data class ComplimentEntity(
    @PrimaryKey val id: String,
    val text: String,
    val category: String,
    val isFavourite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversation_tips")
data class ConversationTipEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val examplesJoined: String
) {
    val examples: List<String>
        get() = examplesJoined.split("|||").filter { it.isNotBlank() }
}

@Entity(tableName = "chat_history")
data class ChatHistoryEntity(
    @PrimaryKey val id: String,
    val userMessage: String,
    val alexResponse: String,
    val style: String,
    val mode: String, // "offline" or "online"
    val timestamp: Long = System.currentTimeMillis(),
    val syncedToCloud: Boolean = false
)

@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val id: String, // Deterministic: "${contentType}_${contentId}"
    val contentId: String,
    val contentType: String, // "quote" or "compliment"
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToCloud: Boolean = false
)

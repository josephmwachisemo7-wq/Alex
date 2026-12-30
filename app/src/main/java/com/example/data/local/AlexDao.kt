package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AlexDao {
    // --- Quotes ---
    @Query("SELECT * FROM quotes ORDER BY id ASC")
    fun observeAllQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuotes(quotes: List<QuoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuotes(quotes: List<QuoteEntity>)

    @Query("UPDATE quotes SET isFavourite = :favourite WHERE id = :id")
    suspend fun setQuoteFavourite(id: String, favourite: Boolean)

    @Query("SELECT * FROM quotes WHERE id = :id LIMIT 1")
    suspend fun getQuoteById(id: String): QuoteEntity?

    // --- Compliments ---
    @Query("SELECT * FROM compliments ORDER BY id ASC")
    fun observeAllCompliments(): Flow<List<ComplimentEntity>>

    @Query("SELECT COUNT(*) FROM compliments")
    suspend fun countCompliments(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompliments(compliments: List<ComplimentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompliments(compliments: List<ComplimentEntity>)

    @Query("UPDATE compliments SET isFavourite = :favourite WHERE id = :id")
    suspend fun setComplimentFavourite(id: String, favourite: Boolean)

    @Query("SELECT * FROM compliments WHERE id = :id LIMIT 1")
    suspend fun getComplimentById(id: String): ComplimentEntity?

    // --- Conversation Tips ---
    @Query("SELECT * FROM conversation_tips ORDER BY id ASC")
    fun observeConversationTips(): Flow<List<ConversationTipEntity>>

    @Query("SELECT COUNT(*) FROM conversation_tips")
    suspend fun countTips(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTips(tips: List<ConversationTipEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTips(tips: List<ConversationTipEntity>)

    // --- Chat History ---
    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    fun observeChatHistory(): Flow<List<ChatHistoryEntity>>

    @Query("SELECT * FROM chat_history WHERE syncedToCloud = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedHistory(): List<ChatHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(entry: ChatHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChatMessagesIgnore(entries: List<ChatHistoryEntity>)

    @Query("UPDATE chat_history SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markHistorySynced(id: String)

    @Query("DELETE FROM chat_history")
    suspend fun clearChatHistory()

    // --- Favourites ---
    @Query("SELECT * FROM favourites ORDER BY createdAt DESC")
    fun observeFavourites(): Flow<List<FavouriteEntity>>

    @Query("SELECT * FROM favourites WHERE syncedToCloud = 0")
    suspend fun getUnsyncedFavourites(): List<FavouriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavourite(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE id = :id")
    suspend fun deleteFavourite(id: String)

    @Query("UPDATE favourites SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markFavouriteSynced(id: String)
}

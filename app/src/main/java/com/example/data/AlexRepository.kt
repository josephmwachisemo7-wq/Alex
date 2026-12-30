package com.example.data

import com.example.data.local.AlexDao
import com.example.data.local.ChatHistoryEntity
import com.example.data.local.ComplimentEntity
import com.example.data.local.ConversationTipEntity
import com.example.data.local.FavouriteEntity
import com.example.data.local.QuoteEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesStore
import com.example.data.remote.AlexCloudRepository
import com.example.data.remote.RemoteAppSettings
import com.example.data.remote.RemoteDailyContent
import com.example.data.seed.PreloadedCoachingData
import com.example.data.seed.PreloadedCompliments
import com.example.data.seed.PreloadedQuotesPart1
import com.example.data.seed.PreloadedQuotesPart2
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

data class SyncSummary(
    val uploadedFavourites: Int = 0,
    val uploadedMessages: Int = 0,
    val pulledFavourites: Int = 0,
    val pulledMessages: Int = 0,
    val announcement: String? = null
)

class AlexRepository(
    private val dao: AlexDao,
    private val prefsStore: UserPreferencesStore,
    private val cloud: AlexCloudRepository
) {
    val quotes: Flow<List<QuoteEntity>> = dao.observeAllQuotes()
    val compliments: Flow<List<ComplimentEntity>> = dao.observeAllCompliments()
    val conversationTips: Flow<List<ConversationTipEntity>> = dao.observeConversationTips()
    val chatHistory: Flow<List<ChatHistoryEntity>> = dao.observeChatHistory()
    val favourites: Flow<List<FavouriteEntity>> = dao.observeFavourites()
    val preferences: Flow<UserPreferences> = prefsStore.preferences

    suspend fun ensureSeeded() {
        val allQuotes = PreloadedQuotesPart1.quotes + PreloadedQuotesPart2.quotes
        if (dao.countQuotes() < allQuotes.size) {
            dao.insertQuotes(allQuotes)
        }
        if (dao.countCompliments() < PreloadedCompliments.compliments.size) {
            dao.insertCompliments(PreloadedCompliments.compliments)
        }
        if (dao.countTips() < PreloadedCoachingData.tips.size) {
            dao.insertTips(PreloadedCoachingData.tips)
        }
    }

    suspend fun toggleQuoteFavourite(quote: QuoteEntity) {
        val nextFav = !quote.isFavourite
        dao.setQuoteFavourite(quote.id, nextFav)
        val favId = "quote_${quote.id}"
        if (nextFav) {
            dao.insertFavourite(
                FavouriteEntity(
                    id = favId,
                    contentId = quote.id,
                    contentType = "quote",
                    syncedToCloud = false
                )
            )
            if (cloud.currentUserIdOrNull() != null) {
                val res = cloud.saveFavourite(quote.id, "quote")
                if (res.isSuccess) dao.markFavouriteSynced(favId)
            }
        } else {
            dao.deleteFavourite(favId)
            if (cloud.currentUserIdOrNull() != null) {
                cloud.removeFavourite(quote.id, "quote")
            }
        }
    }

    suspend fun toggleComplimentFavourite(compliment: ComplimentEntity) {
        val nextFav = !compliment.isFavourite
        dao.setComplimentFavourite(compliment.id, nextFav)
        val favId = "compliment_${compliment.id}"
        if (nextFav) {
            dao.insertFavourite(
                FavouriteEntity(
                    id = favId,
                    contentId = compliment.id,
                    contentType = "compliment",
                    syncedToCloud = false
                )
            )
            if (cloud.currentUserIdOrNull() != null) {
                val res = cloud.saveFavourite(compliment.id, "compliment")
                if (res.isSuccess) dao.markFavouriteSynced(favId)
            }
        } else {
            dao.deleteFavourite(favId)
            if (cloud.currentUserIdOrNull() != null) {
                cloud.removeFavourite(compliment.id, "compliment")
            }
        }
    }

    suspend fun saveCustomComplimentFavourite(text: String, category: String): ComplimentEntity {
        val id = "comp_custom_${UUID.randomUUID().toString().take(8)}"
        val entity = ComplimentEntity(
            id = id,
            text = text,
            category = category,
            isFavourite = true
        )
        dao.insertCompliments(listOf(entity))
        dao.setComplimentFavourite(id, true)
        val favId = "compliment_$id"
        dao.insertFavourite(
            FavouriteEntity(
                id = favId,
                contentId = id,
                contentType = "compliment",
                syncedToCloud = false
            )
        )
        if (cloud.currentUserIdOrNull() != null) {
            val res = cloud.saveFavourite(id, "compliment")
            if (res.isSuccess) dao.markFavouriteSynced(favId)
        }
        return entity
    }

    suspend fun recordChatTurn(
        userMessage: String,
        alexResponse: String,
        style: String,
        mode: String
    ): ChatHistoryEntity {
        val entry = ChatHistoryEntity(
            id = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}",
            userMessage = userMessage,
            alexResponse = alexResponse,
            style = style,
            mode = mode,
            timestamp = System.currentTimeMillis(),
            syncedToCloud = false
        )
        dao.insertChatMessage(entry)
        if (cloud.currentUserIdOrNull() != null) {
            val res = cloud.saveHistoryEntry(
                localId = entry.id,
                userMessage = entry.userMessage,
                alexResponse = entry.alexResponse,
                style = entry.style,
                mode = entry.mode
            )
            if (res.isSuccess) dao.markHistorySynced(entry.id)
        }
        return entry
    }

    suspend fun clearAllChatHistory(): Result<Unit> {
        dao.clearChatHistory()
        return if (cloud.currentUserIdOrNull() != null) {
            cloud.clearCloudHistory()
        } else {
            Result.success(Unit)
        }
    }

    suspend fun syncWithCloud(dateKey: String): Result<Pair<SyncSummary, Pair<RemoteDailyContent?, RemoteAppSettings?>>> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google to sync with cloud."))

        val prefs = prefsStore.preferences.first()
        var uploadedFavs = 0
        var uploadedMsgs = 0
        var pulledFavs = 0
        var pulledMsgs = 0

        cloud.upsertUserProfile(
            username = prefs.userName.ifBlank { user.displayName ?: "Friend" },
            email = user.email,
            profileImage = user.photoUrl?.toString(),
            darkMode = prefs.darkMode,
            dailyNotifications = prefs.dailyNotifications,
            preferredStyle = prefs.preferredStyle,
            useOnlineAi = prefs.useOnlineAi
        )

        // Upload unsynced local favourites (deterministic doc IDs avoid duplicates)
        dao.getUnsyncedFavourites().forEach { fav ->
            val res = cloud.saveFavourite(fav.contentId, fav.contentType)
            if (res.isSuccess) {
                dao.markFavouriteSynced(fav.id)
                uploadedFavs++
            }
        }

        // Upload unsynced local chat history
        dao.getUnsyncedHistory().forEach { msg ->
            val res = cloud.saveHistoryEntry(
                localId = msg.id,
                userMessage = msg.userMessage,
                alexResponse = msg.alexResponse,
                style = msg.style,
                mode = msg.mode
            )
            if (res.isSuccess) {
                dao.markHistorySynced(msg.id)
                uploadedMsgs++
            }
        }

        // Pull cloud favourites
        cloud.fetchUserFavourites().onSuccess { remoteFavs ->
            remoteFavs.forEach { fav ->
                val localId = "${fav.contentType}_${fav.contentId}"
                dao.insertFavourite(
                    FavouriteEntity(
                        id = localId,
                        contentId = fav.contentId,
                        contentType = fav.contentType,
                        createdAt = fav.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        syncedToCloud = true
                    )
                )
                if (fav.contentType == "quote") {
                    dao.setQuoteFavourite(fav.contentId, true)
                } else {
                    dao.setComplimentFavourite(fav.contentId, true)
                }
                pulledFavs++
            }
        }

        // Pull cloud history without duplicates
        cloud.fetchUserHistory().onSuccess { remoteMsgs ->
            val mapped = remoteMsgs.map { remote ->
                val cleanId = remote.id.removePrefix("${user.uid}_").ifBlank { "cloud_${remote.hashCode()}" }
                ChatHistoryEntity(
                    id = cleanId,
                    userMessage = remote.userMessage,
                    alexResponse = remote.alexResponse,
                    style = remote.style.ifBlank { "Confident" },
                    mode = remote.mode.ifBlank { "offline" },
                    timestamp = remote.timestamp?.toDate()?.time ?: System.currentTimeMillis(),
                    syncedToCloud = true
                )
            }
            if (mapped.isNotEmpty()) {
                dao.insertChatMessagesIgnore(mapped)
                pulledMsgs = mapped.size
            }
        }

        // Pull any optional cloud-curated content additions
        cloud.fetchPublicQuotes().onSuccess { remoteQuotes ->
            if (remoteQuotes.isNotEmpty()) {
                dao.insertQuotes(remoteQuotes.map {
                    QuoteEntity(id = it.id, text = it.text, category = it.category, author = it.author)
                })
            }
        }
        cloud.fetchPublicCompliments().onSuccess { remoteCompliments ->
            if (remoteCompliments.isNotEmpty()) {
                dao.insertCompliments(remoteCompliments.map {
                    ComplimentEntity(id = it.id, text = it.text, category = it.category)
                })
            }
        }
        cloud.fetchPublicTips().onSuccess { remoteTips ->
            if (remoteTips.isNotEmpty()) {
                dao.insertTips(remoteTips.map {
                    ConversationTipEntity(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        category = it.category,
                        examplesJoined = it.examples.joinToString("|||")
                    )
                })
            }
        }

        val daily = cloud.fetchDailyContent(dateKey).getOrNull()
        val settings = cloud.fetchAppSettings().getOrNull()

        return Result.success(
            SyncSummary(
                uploadedFavourites = uploadedFavs,
                uploadedMessages = uploadedMsgs,
                pulledFavourites = pulledFavs,
                pulledMessages = pulledMsgs,
                announcement = settings?.announcement?.takeIf { it.isNotBlank() }
            ) to (daily to settings)
        )
    }

    suspend fun setUserName(name: String) = prefsStore.setUserName(name)
    suspend fun setDarkMode(enabled: Boolean) = prefsStore.setDarkMode(enabled)
    suspend fun setDailyNotifications(enabled: Boolean) = prefsStore.setDailyNotifications(enabled)
    suspend fun setPreferredStyle(style: String) = prefsStore.setPreferredStyle(style)
    suspend fun setUseOnlineAi(enabled: Boolean) = prefsStore.setUseOnlineAi(enabled)
    suspend fun setOfflineModeEntered(entered: Boolean) = prefsStore.setOfflineModeEntered(entered)
    suspend fun toggleChallengeCompleted(dateKey: String) = prefsStore.toggleChallengeCompleted(dateKey)
}

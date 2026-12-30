package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AlexCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ).also { firestore ->
            try {
                firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
            } catch (_: Exception) {
                // Settings already configured on this instance
            }
        }
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun currentUserIdOrNull(): String? = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    suspend fun upsertUserProfile(
        username: String,
        email: String?,
        profileImage: String?,
        darkMode: Boolean,
        dailyNotifications: Boolean,
        preferredStyle: String,
        useOnlineAi: Boolean
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val safeName = username.trim().ifBlank { "Friend" }.take(60)
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            val prefsMap = mapOf(
                "darkMode" to darkMode,
                "dailyNotifications" to dailyNotifications,
                "preferredStyle" to preferredStyle.take(32),
                "useOnlineAi" to useOnlineAi
            )
            if (snapshot.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "username" to safeName,
                    "preferences" to prefsMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) updateMap["email"] = email.take(200)
                if (!profileImage.isNullOrBlank()) updateMap["profileImage"] = profileImage.take(500)
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "username" to safeName,
                    "preferences" to prefsMap,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) createMap["email"] = email.take(200)
                if (!profileImage.isNullOrBlank()) createMap["profileImage"] = profileImage.take(500)
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFavourite(contentId: String, contentType: String): Result<Unit> {
        val safeType = if (contentType == "compliment") "compliment" else "quote"
        var path = "favourites"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId("${uid}_${safeType}_$contentId")
            path = "favourites/$docId"
            val payload = mapOf(
                "userId" to uid,
                "contentId" to contentId.take(128),
                "contentType" to safeType,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("favourites").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFavourite(contentId: String, contentType: String): Result<Unit> {
        val safeType = if (contentType == "compliment") "compliment" else "quote"
        var path = "favourites"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId("${uid}_${safeType}_$contentId")
            path = "favourites/$docId"
            db.collection("favourites").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchUserFavourites(): Result<List<RemoteFavourite>> {
        val path = "favourites"
        return try {
            val uid = requireUserId()
            val snap = db.collection(path)
                .whereEqualTo("userId", uid)
                .get()
                .await()
            val items = snap.toObjects(
                RemoteFavourite::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveHistoryEntry(
        localId: String,
        userMessage: String,
        alexResponse: String,
        style: String,
        mode: String
    ): Result<Unit> {
        var path = "user_history"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId("${uid}_$localId")
            path = "user_history/$docId"
            val safeMode = if (mode == "online") "online" else "offline"
            val payload = mapOf(
                "userId" to uid,
                "userMessage" to userMessage.take(2000),
                "alexResponse" to alexResponse.take(8000),
                "style" to style.take(32),
                "mode" to safeMode,
                "timestamp" to FieldValue.serverTimestamp()
            )
            db.collection("user_history").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchUserHistory(): Result<List<RemoteHistory>> {
        val path = "user_history"
        return try {
            val uid = requireUserId()
            val snap = db.collection(path)
                .whereEqualTo("userId", uid)
                .get()
                .await()
            val items = snap.toObjects(
                RemoteHistory::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun clearCloudHistory(): Result<Unit> {
        val path = "user_history"
        return try {
            val uid = requireUserId()
            val snap = db.collection(path).whereEqualTo("userId", uid).get().await()
            if (!snap.isEmpty) {
                val batch = db.batch()
                snap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPublicQuotes(): Result<List<RemoteQuote>> {
        val path = "quotes"
        return try {
            requireUserId()
            val snap = db.collection(path).get().await()
            Result.success(snap.toObjects(RemoteQuote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPublicCompliments(): Result<List<RemoteCompliment>> {
        val path = "compliments"
        return try {
            requireUserId()
            val snap = db.collection(path).get().await()
            Result.success(snap.toObjects(RemoteCompliment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPublicTips(): Result<List<RemoteConversationTip>> {
        val path = "conversation_tips"
        return try {
            requireUserId()
            val snap = db.collection(path).get().await()
            Result.success(snap.toObjects(RemoteConversationTip::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchDailyContent(dateKey: String): Result<RemoteDailyContent?> {
        val path = "daily_content/$dateKey"
        return try {
            requireUserId()
            val snap = db.collection("daily_content").document(dateKey).get().await()
            Result.success(snap.toObject(RemoteDailyContent::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAppSettings(): Result<RemoteAppSettings?> {
        val path = "app_settings"
        return try {
            requireUserId()
            val snap = db.collection(path).limit(1).get().await()
            Result.success(snap.documents.firstOrNull()?.toObject(RemoteAppSettings::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
}

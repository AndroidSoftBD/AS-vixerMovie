package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChatMessageDoc
import com.example.model.ChatRoomDoc
import com.example.model.CustomMovieDoc
import com.example.model.LeaderboardEntryDoc
import com.example.model.Movie
import com.example.model.PrivateSecurityDoc
import com.example.model.ShopRedemptionDoc
import com.example.model.UserProfileDoc
import com.example.model.WatchStateDoc
import com.example.security.E2eeCrypto
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class VixerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logAndRethrowFirestoreErrors(uid: String, path: String): Flow<T> {
        return catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
            }
            throw error
        }
    }

    suspend fun ensureUserProfileAndLeaderboard(userId: String, rawDisplayName: String): Result<Unit> {
        val safeName = rawDisplayName.trim().ifBlank { "Family Viewer" }.take(50)
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            val fingerprint = E2eeCrypto.fingerprintForUser(uid)
            val refCode = ("VIX" + uid.take(5).uppercase(Locale.US)).take(12)
            if (!snapshot.exists()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "coinBalance" to 250L,
                    "totalWatchMinutes" to 0L,
                    "tier" to "Karma-1.0",
                    "premiumUntilMillis" to 0L,
                    "lifetimePremium" to false,
                    "loginStreak" to 1L,
                    "lastCheckInDay" to "",
                    "referralCode" to refCode,
                    "referralCount" to 0L,
                    "publicKeyFingerprint" to fingerprint,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(profilePayload).await()
            }
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "coinBalance" to (snapshot.getLong("coinBalance") ?: 250L),
                    "tier" to (snapshot.getString("tier") ?: "Karma-1.0"),
                    "loginStreak" to (snapshot.getLong("loginStreak") ?: 1L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                lbRef.set(lbPayload).await()
            }
            val secRef = userRef.collection("private").document("security")
            if (!secRef.get().await().exists()) {
                secRef.set(
                    mapOf(
                        "userId" to uid,
                        "phoneMasked" to "",
                        "phoneVerified" to false,
                        "mfaEnabled" to false,
                        "otpAttempts" to 0L,
                        "e2eePublicKey" to fingerprint,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    fun observePrivateSecurity(userId: String): Flow<PrivateSecurityDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/private/security"
        emitAll(
            db.collection("users").document(uid).collection("private").document("security")
                .snapshots()
                .map { it.toObject(PrivateSecurityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun updatePrivateSecurity(
        userId: String,
        phoneMasked: String,
        phoneVerified: Boolean,
        mfaEnabled: Boolean,
        otpAttempts: Long
    ): Result<Unit> {
        val path = "users/$userId/private/security"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("private").document("security")
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "phoneMasked" to phoneMasked.take(30),
                        "phoneVerified" to phoneVerified,
                        "mfaEnabled" to mfaEnabled,
                        "otpAttempts" to otpAttempts.coerceIn(0L, 10L),
                        "e2eePublicKey" to E2eeCrypto.fingerprintForUser(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "phoneMasked" to phoneMasked.take(30),
                        "phoneVerified" to phoneVerified,
                        "mfaEnabled" to mfaEnabled,
                        "otpAttempts" to otpAttempts.coerceIn(0L, 10L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeCustomMovies(userId: String): Flow<List<Movie>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/custom_movies"
        emitAll(
            db.collection("users").document(uid).collection("custom_movies")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomMovieDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toMovie() }
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun addCustomMovie(userId: String, movie: Movie): Result<Unit> {
        val docId = movie.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "custom_${System.currentTimeMillis()}" }
        val path = "users/$userId/custom_movies/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "title" to movie.title.take(120),
                "lang" to movie.lang,
                "year" to movie.year.toLong().coerceIn(1900L, 2100L),
                "duration" to movie.duration.take(30),
                "quality" to movie.quality.take(30),
                "poster" to movie.poster.take(1000),
                "videoUrl" to movie.videoUrl.take(1000),
                "mediaType" to if (movie.type == "embed") "embed" else "video",
                "synopsis" to movie.synopsis.take(600),
                "newRelease" to movie.isNew,
                "addedAt" to movie.addedAt,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("custom_movies").document(docId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeWatchStates(userId: String): Flow<Map<String, WatchStateDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/watch_state"
        emitAll(
            db.collection("users").document(uid).collection("watch_state")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchStateDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.movieId }
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun upsertWatchState(
        userId: String,
        movieId: String,
        favorite: Boolean,
        watchedSeconds: Long,
        lastWatchedAtMillis: Long
    ): Result<Unit> {
        val safeMovieId = movieId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "users/$userId/watch_state/$safeMovieId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("watch_state").document(safeMovieId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "movieId" to safeMovieId,
                        "favorite" to favorite,
                        "watchedSeconds" to watchedSeconds.coerceIn(0L, 864000L),
                        "lastWatchedAtMillis" to lastWatchedAtMillis.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "favorite" to favorite,
                        "watchedSeconds" to watchedSeconds.coerceIn(0L, 864000L),
                        "lastWatchedAtMillis" to lastWatchedAtMillis.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntryDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereGreaterThanOrEqualTo("coinBalance", 0L)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.coinBalance }
                        .take(25)
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun updateWalletAndLeaderboard(
        userId: String,
        displayName: String,
        newCoinBalance: Long,
        newTotalWatchMinutes: Long,
        tier: String,
        premiumUntilMillis: Long,
        lifetimePremium: Boolean,
        loginStreak: Long,
        lastCheckInDay: String,
        referralCount: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeName = displayName.trim().ifBlank { "Family Viewer" }.take(50)
            val clampedCoins = newCoinBalance.coerceIn(0L, 999_999_999_999L)
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            batch.update(
                userRef,
                mapOf(
                    "displayName" to safeName,
                    "coinBalance" to clampedCoins,
                    "totalWatchMinutes" to newTotalWatchMinutes.coerceIn(0L, 10_000_000L),
                    "tier" to if (tier == "Karma-1.1 ultra") "Karma-1.1 ultra" else "Karma-1.0",
                    "premiumUntilMillis" to premiumUntilMillis.coerceAtLeast(0L),
                    "lifetimePremium" to lifetimePremium,
                    "loginStreak" to loginStreak.coerceIn(0L, 36500L),
                    "lastCheckInDay" to lastCheckInDay.take(20),
                    "referralCount" to referralCount.coerceIn(0L, 100000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val lbRef = db.collection("leaderboard").document(uid)
            batch.update(
                lbRef,
                mapOf(
                    "displayName" to safeName,
                    "coinBalance" to clampedCoins,
                    "tier" to if (tier == "Karma-1.1 ultra") "Karma-1.1 ultra" else "Karma-1.0",
                    "loginStreak" to loginStreak.coerceIn(0L, 36500L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeShopRedemptions(userId: String): Flow<List<ShopRedemptionDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/shop_items"
        emitAll(
            db.collection("users").document(uid).collection("shop_items")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ShopRedemptionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun recordShopRedemption(
        userId: String,
        itemId: String,
        itemTitle: String,
        category: String,
        coinCost: Long
    ): Result<Unit> {
        val docId = "${itemId}_${System.currentTimeMillis()}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        val path = "users/$userId/shop_items/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("shop_items").document(docId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "itemId" to itemId.take(64),
                        "itemTitle" to itemTitle.take(100),
                        "category" to category.take(40),
                        "coinCost" to coinCost.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultFamilyRoom(userId: String): Result<String> {
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val roomId = "family_room_$safeUid".take(120)
        val path = "chat_rooms/$roomId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val roomRef = db.collection("chat_rooms").document(roomId)
            if (!roomRef.get().await().exists()) {
                val participants = listOf(uid, "androidsoft_family_concierge")
                val welcomeCipher = E2eeCrypto.encrypt(
                    plaintext = "Welcome to VixerMovie E2EE Family Hub! Messages, photos, and call logs here are encrypted end-to-end.",
                    roomId = roomId,
                    participantUids = participants
                )
                roomRef.set(
                    mapOf(
                        "participantUids" to participants,
                        "roomTitle" to "Family Circle • E2EE",
                        "lastMessageCipher" to welcomeCipher.ciphertext,
                        "lastMessageType" to "text",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                val msgId = "welcome_${System.currentTimeMillis()}"
                roomRef.collection("messages").document(msgId).set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to "AndroidSoft E2EE",
                        "participantUids" to participants,
                        "messageType" to "text",
                        "ciphertext" to welcomeCipher.ciphertext,
                        "iv" to welcomeCipher.iv,
                        "callDurationSec" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createDirectChatRoom(userId: String, partnerUidInput: String, roomTitle: String): Result<String> {
        val partnerUid = partnerUidInput.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        if (partnerUid.isBlank()) return Result.failure(IllegalArgumentException("Partner ID cannot be empty"))
        val sorted = listOf(userId, partnerUid).sorted()
        val roomId = "dm_${sorted[0].take(40)}_${sorted[1].take(40)}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "chat_rooms/$roomId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val roomRef = db.collection("chat_rooms").document(roomId)
            if (!roomRef.get().await().exists()) {
                val initCipher = E2eeCrypto.encrypt("E2EE channel established", roomId, sorted)
                roomRef.set(
                    mapOf(
                        "participantUids" to sorted,
                        "roomTitle" to roomTitle.trim().ifBlank { "Family Chat" }.take(80),
                        "lastMessageCipher" to initCipher.ciphertext,
                        "lastMessageType" to "text",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeChatRooms(userId: String): Flow<List<ChatRoomDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "chat_rooms"
        emitAll(
            db.collection("chat_rooms")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    fun observeChatMessages(roomId: String, userId: String): Flow<List<ChatMessageDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "chat_rooms/$roomId/messages"
        emitAll(
            db.collection("chat_rooms").document(roomId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .logAndRethrowFirestoreErrors(uid, path)
        )
    }

    suspend fun sendEncryptedMessage(
        roomId: String,
        userId: String,
        senderName: String,
        participantUids: List<String>,
        messageType: String,
        plaintextPayload: String,
        mediaName: String? = null,
        callDurationSec: Long = 0L
    ): Result<Unit> {
        val msgId = "msg_${System.currentTimeMillis()}_${(100..999).random()}"
        val path = "chat_rooms/$roomId/messages/$msgId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val encrypted = E2eeCrypto.encrypt(plaintextPayload, roomId, participantUids)
            val messageMap = mutableMapOf<String, Any?>(
                "senderId" to uid,
                "senderName" to senderName.trim().ifBlank { "Family Viewer" }.take(50),
                "participantUids" to participantUids,
                "messageType" to messageType,
                "ciphertext" to encrypted.ciphertext.take(64000),
                "iv" to encrypted.iv.take(64),
                "mediaName" to mediaName?.take(120),
                "callDurationSec" to callDurationSec.coerceIn(0L, 86400L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val roomRef = db.collection("chat_rooms").document(roomId)
            val msgRef = roomRef.collection("messages").document(msgId)
            val batch = db.batch()
            batch.set(msgRef, messageMap)
            batch.update(
                roomRef,
                mapOf(
                    "lastMessageCipher" to encrypted.ciphertext.take(2000),
                    "lastMessageType" to messageType,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}

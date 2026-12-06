package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Family Viewer",
    val coinBalance: Long = 0L,
    val totalWatchMinutes: Long = 0L,
    val tier: String = "Karma-1.0",
    val premiumUntilMillis: Long = 0L,
    val lifetimePremium: Boolean = false,
    val loginStreak: Long = 1L,
    val lastCheckInDay: String = "",
    val referralCode: String = "VIXFAMILY",
    val referralCount: Long = 0L,
    val publicKeyFingerprint: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasActivePremium(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return lifetimePremium || tier == "Karma-1.1 ultra" && (premiumUntilMillis == 0L || premiumUntilMillis > nowMillis)
    }
}

@Keep
@IgnoreExtraProperties
data class PrivateSecurityDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneMasked: String = "",
    val phoneVerified: Boolean = false,
    val mfaEnabled: Boolean = false,
    val otpAttempts: Long = 0L,
    val e2eePublicKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomMovieDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val lang: String = "American",
    val year: Long = 2025L,
    val duration: String = "1h 45m",
    val quality: String = "1080p HD",
    val poster: String = "",
    val videoUrl: String = "",
    val mediaType: String = "video",
    val synopsis: String = "",
    val newRelease: Boolean = true,
    val addedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMovie(): Movie = Movie(
        id = id.ifBlank { "custom_$addedAt" },
        title = title,
        lang = lang,
        year = year.toInt(),
        duration = duration,
        quality = quality,
        poster = poster,
        videoUrl = videoUrl,
        type = mediaType,
        isNew = newRelease,
        addedAt = addedAt,
        synopsis = synopsis,
        actors = "Community Added",
        premiumOnly = false,
        fallbackResId = MovieSeedCatalog.fallbackDrawableForLanguage(lang)
    )
}

@Keep
@IgnoreExtraProperties
data class WatchStateDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val favorite: Boolean = false,
    val watchedSeconds: Long = 0L,
    val lastWatchedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShopRedemptionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val category: String = "",
    val coinCost: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Viewer",
    val coinBalance: Long = 0L,
    val tier: String = "Karma-1.0",
    val loginStreak: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatRoomDoc(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val roomTitle: String = "Family Chat",
    val lastMessageCipher: String = "",
    val lastMessageType: String = "text",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantUids: List<String> = emptyList(),
    val messageType: String = "text",
    val ciphertext: String = "",
    val iv: String = "",
    val mediaName: String? = null,
    val callDurationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

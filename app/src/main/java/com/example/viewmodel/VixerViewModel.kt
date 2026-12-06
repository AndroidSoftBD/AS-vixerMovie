package com.example.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalAppPrefs
import com.example.data.LocalPreferencesStore
import com.example.data.VixerRepository
import com.example.model.ChatMessageDoc
import com.example.model.ChatRoomDoc
import com.example.model.LanguageCategory
import com.example.model.LeaderboardEntryDoc
import com.example.model.Movie
import com.example.model.MovieSeedCatalog
import com.example.model.PrivateSecurityDoc
import com.example.model.ShopRedemptionDoc
import com.example.model.SortOption
import com.example.model.UiState
import com.example.model.UserProfileDoc
import com.example.model.WatchStateDoc
import com.example.notifications.NotificationHelper
import com.example.security.InputSanitizer
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WatchMilestone(
    val minutesRequired: Int,
    val label: String,
    val coinsReward: Long
)

data class ShopOffer(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val coinCost: Long,
    val durationDays: Int = 0,
    val grantsLifetime: Boolean = false,
    val grantsUltraTier: Boolean = false
)

data class OtpUiState(
    val phoneNumber: String = "",
    val codeSent: Boolean = false,
    val generatedCode: String = "",
    val expiresAtMillis: Long = 0L,
    val cooldownSeconds: Int = 0,
    val failedAttempts: Int = 0,
    val requiresPhoneReentry: Boolean = false,
    val isSubmitting: Boolean = false,
    val smsPreviewBanner: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class VixerViewModel(
    private val repository: VixerRepository,
    private val localStore: LocalPreferencesStore,
    private val appContext: Context,
    val currentUserId: String,
    val currentUserDisplayName: String
) : ViewModel() {

    companion object {
        private const val TAG = "VixerViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
        const val AUTO_SYNC_INTERVAL_SECONDS = 300

        val WATCH_MILESTONES = listOf(
            WatchMilestone(10, "10 Minutes", 100L),
            WatchMilestone(40, "40 Minutes", 900L),
            WatchMilestone(60, "1 Hour", 9_000L),
            WatchMilestone(120, "2 Hours", 90_000L),
            WatchMilestone(180, "3 Hours", 90_000_000L)
        )

        val PREMIUM_AND_SHOP_OFFERS = listOf(
            ShopOffer(
                id = "pass_3d",
                title = "3 Days Karma-1.1 ultra",
                subtitle = "Unlock all Karma-1.1 ultra movies for 3 days",
                category = "Premium Pass",
                coinCost = 1_000L,
                durationDays = 3,
                grantsUltraTier = true
            ),
            ShopOffer(
                id = "pass_70d",
                title = "70 Days Karma-1.1 ultra",
                subtitle = "Extended family pass with ultra access",
                category = "Premium Pass",
                coinCost = 18_000L,
                durationDays = 70,
                grantsUltraTier = true
            ),
            ShopOffer(
                id = "pass_1y",
                title = "1 Year Karma-1.1 ultra",
                subtitle = "Full year of Karma-1.1 ultra cinema",
                category = "Premium Pass",
                coinCost = 9_090_000L,
                durationDays = 365,
                grantsUltraTier = true
            ),
            ShopOffer(
                id = "pass_lifetime",
                title = "Lifetime Karma-1.1 ultra",
                subtitle = "Permanent unlimited ultra access (900,999,999 Lakh tier)",
                category = "Lifetime Pass",
                coinCost = 900_999_999L,
                grantsLifetime = true,
                grantsUltraTier = true
            ),
            ShopOffer(
                id = "item_family_badge",
                title = "Golden Family Theater Badge",
                subtitle = "Exclusive digital emblem on leaderboard",
                category = "Digital Item",
                coinCost = 500L
            ),
            ShopOffer(
                id = "item_neon_frame",
                title = "Crimson-Cyan Neon Frame",
                subtitle = "Futuristic profile frame for E2EE chat",
                category = "Digital Item",
                coinCost = 1_200L
            ),
            ShopOffer(
                id = "item_sound_pack",
                title = "Cinema Dolby Room Theme",
                subtitle = "Exclusive digital room ambience pack",
                category = "Digital Item",
                coinCost = 2_500L
            )
        )
    }

    val localPrefs: StateFlow<LocalAppPrefs> = localStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LocalAppPrefs())

    val userProfileState: StateFlow<UiState<UserProfileDoc?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfileDoc?, UiState<UserProfileDoc?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load profile")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val privateSecurityState: StateFlow<UiState<PrivateSecurityDoc?>> = repository.observePrivateSecurity(currentUserId)
        .map<PrivateSecurityDoc?, UiState<PrivateSecurityDoc?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load security settings")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val customMoviesState: StateFlow<UiState<List<Movie>>> = repository.observeCustomMovies(currentUserId)
        .map<List<Movie>, UiState<List<Movie>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load custom movies")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val watchStatesMap: StateFlow<Map<String, WatchStateDoc>> = repository.observeWatchStates(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Watch states error", firestoreError ?: error)
            emit(emptyMap())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntryDoc>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntryDoc>, UiState<List<LeaderboardEntryDoc>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load leaderboard")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val shopRedemptionsState: StateFlow<List<ShopRedemptionDoc>> = repository.observeShopRedemptions(currentUserId)
        .catch { error ->
            if (error is CancellationException && generateSequence<Throwable>(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>().firstOrNull() == null
            ) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val chatRoomsState: StateFlow<UiState<List<ChatRoomDoc>>> = repository.observeChatRooms(currentUserId)
        .map<List<ChatRoomDoc>, UiState<List<ChatRoomDoc>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load chat rooms")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _selectedRoomId = MutableStateFlow<String?>(null)
    val selectedRoomId: StateFlow<String?> = _selectedRoomId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeMessagesState: StateFlow<UiState<List<ChatMessageDoc>>> = _selectedRoomId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeChatMessages(roomId, currentUserId)
                    .map<List<ChatMessageDoc>, UiState<List<ChatMessageDoc>>> { UiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Failed to load messages")) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    // Discovery & filter states
    private val _selectedLanguage = MutableStateFlow(LanguageCategory.ALL)
    val selectedLanguage: StateFlow<LanguageCategory> = _selectedLanguage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.LATEST_FIRST)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _myListOnly = MutableStateFlow(false)
    val myListOnly: StateFlow<Boolean> = _myListOnly.asStateFlow()

    // Sync engine states
    private val _syncCountdownSeconds = MutableStateFlow(AUTO_SYNC_INTERVAL_SECONDS)
    val syncCountdownSeconds: StateFlow<Int> = _syncCountdownSeconds.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isInitialLoading = MutableStateFlow(true)
    val isInitialLoading: StateFlow<Boolean> = _isInitialLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _otpUiState = MutableStateFlow(OtpUiState())
    val otpUiState: StateFlow<OtpUiState> = _otpUiState.asStateFlow()

    // Combined live movie catalog (initial 16 + synced from pool + custom Firestore movies)
    val allCatalogMovies: StateFlow<List<Movie>> = combine(
        localPrefs,
        customMoviesState
    ) { prefs, customState ->
        val syncedIds = prefs.syncedMovieIds
        val syncedMovies = syncedIds.mapNotNull { id ->
            MovieSeedCatalog.syncPoolQueue.firstOrNull { it.id == id }
        }.mapIndexed { index, movie ->
            val offsetTs = if (prefs.lastSyncMillis > 0L) (prefs.lastSyncMillis / 1000L) + index else movie.addedAt
            movie.copy(isNew = true, addedAt = offsetTs)
        }
        val customMovies = (customState as? UiState.Success)?.data ?: emptyList()
        val combined = (customMovies + syncedMovies + MovieSeedCatalog.initialMovies)
            .distinctBy { it.id }
        combined
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MovieSeedCatalog.initialMovies)

    // Language counts for pill tabs
    val languageCounts: StateFlow<Map<LanguageCategory, Int>> = allCatalogMovies.map { movies ->
        val map = mutableMapOf<LanguageCategory, Int>()
        map[LanguageCategory.ALL] = movies.size
        LanguageCategory.entries.filter { it != LanguageCategory.ALL }.forEach { cat ->
            map[cat] = movies.count { it.lang.equals(cat.label, ignoreCase = true) }
        }
        map
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    // Filtered and sorted grid movies
    val filteredMovies: StateFlow<List<Movie>> = combine(
        allCatalogMovies,
        _selectedLanguage,
        _searchQuery,
        _sortOption,
        _myListOnly,
        watchStatesMap,
        localPrefs
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val movies = values[0] as List<Movie>
        val lang = values[1] as LanguageCategory
        val query = (values[2] as String).trim().lowercase(Locale.US)
        val sort = values[3] as SortOption
        val myList = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val watchMap = values[5] as Map<String, WatchStateDoc>
        val prefs = values[6] as LocalAppPrefs

        val filtered = movies.filter { movie ->
            val matchesLang = lang == LanguageCategory.ALL || movie.lang.equals(lang.label, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                movie.title.lowercase(Locale.US).contains(query) ||
                movie.lang.lowercase(Locale.US).contains(query) ||
                movie.actors.lowercase(Locale.US).contains(query)
            val isFav = watchMap[movie.id]?.favorite == true || prefs.localFavoriteIds.contains(movie.id)
            val matchesFav = !myList || isFav
            matchesLang && matchesQuery && matchesFav
        }

        when (sort) {
            SortOption.LATEST_FIRST -> filtered.sortedByDescending { it.addedAt }
            SortOption.TITLE_AZ -> filtered.sortedBy { it.title.lowercase(Locale.US) }
            SortOption.RELEASE_YEAR -> filtered.sortedByDescending { it.year }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MovieSeedCatalog.initialMovies)

    // Continue watching shelf (up to 6 most recently watched)
    val continueWatchingMovies: StateFlow<List<Movie>> = combine(
        allCatalogMovies,
        watchStatesMap
    ) { movies, watchMap ->
        watchMap.values
            .filter { it.lastWatchedAtMillis > 0L }
            .sortedByDescending { it.lastWatchedAtMillis }
            .take(6)
            .mapNotNull { state -> movies.firstOrNull { it.id == state.movieId } }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var activeWatchSessionSeconds = 0
    private val awardedMilestonesThisSession = mutableSetOf<Int>()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileAndLeaderboard(currentUserId, currentUserDisplayName)
            val roomResult = repository.ensureDefaultFamilyRoom(currentUserId)
            roomResult.getOrNull()?.let { _selectedRoomId.value = it }
            delay(450L)
            _isInitialLoading.value = false
        }
        startAutoSyncTimer()
        observeNetworkConnectivity()
    }

    private fun startAutoSyncTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val next = _syncCountdownSeconds.value - 1
                if (next <= 0) {
                    _syncCountdownSeconds.value = AUTO_SYNC_INTERVAL_SECONDS
                    triggerFeedSync(manual = false)
                } else {
                    _syncCountdownSeconds.value = next
                }
            }
        }
    }

    private fun observeNetworkConnectivity() {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        try {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isOnline.value = true
                }

                override fun onLost(network: Network) {
                    _isOnline.value = checkCurrentConnectivity()
                }
            })
        } catch (_: Exception) {
            // Fallback already handled via checkCurrentConnectivity
        }
    }

    private fun checkCurrentConnectivity(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun triggerFeedSync(manual: Boolean = true) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            delay(650L)
            val prefs = localPrefs.value
            val currentIds = prefs.syncedMovieIds
            val remaining = MovieSeedCatalog.syncPoolQueue.filter { it.id !in currentIds }
            val updatedIds: List<String>
            val newCycle: Int
            if (remaining.isNotEmpty()) {
                val nextBatch = remaining.take(2).map { it.id }
                updatedIds = (nextBatch + currentIds).distinct()
                newCycle = prefs.syncCycleCount
            } else {
                // Graceful timestamp cycling when queue completes
                updatedIds = currentIds.ifEmpty { MovieSeedCatalog.syncPoolQueue.take(2).map { it.id } }
                newCycle = prefs.syncCycleCount + 1
            }
            localStore.recordSyncedMovies(
                orderedIds = updatedIds,
                timestampMillis = System.currentTimeMillis(),
                cycleCount = newCycle
            )
            if (manual) {
                _syncCountdownSeconds.value = AUTO_SYNC_INTERVAL_SECONDS
            }
            _isSyncing.value = false
            _toastMessage.value = "New latest movies added!"
        }
    }

    fun resetFeedData() {
        viewModelScope.launch {
            localStore.resetFeedData()
            _syncCountdownSeconds.value = AUTO_SYNC_INTERVAL_SECONDS
            _selectedLanguage.value = LanguageCategory.ALL
            _searchQuery.value = ""
            _myListOnly.value = false
            _toastMessage.value = "Feed data reset to initial 16 catalog entries."
        }
    }

    fun selectLanguage(category: LanguageCategory) {
        _selectedLanguage.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun toggleMyListOnly() {
        _myListOnly.value = !_myListOnly.value
    }

    fun resetAllFilters() {
        _selectedLanguage.value = LanguageCategory.ALL
        _searchQuery.value = ""
        _myListOnly.value = false
    }

    fun toggleLargeText() {
        viewModelScope.launch {
            localStore.setLargeText(!localPrefs.value.largeTextEnabled)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun isMovieFavorite(movieId: String): Boolean {
        return watchStatesMap.value[movieId]?.favorite == true ||
            localPrefs.value.localFavoriteIds.contains(movieId)
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val currentFav = isMovieFavorite(movie.id)
            val nextFav = !currentFav
            localStore.setLocalFavorite(movie.id, nextFav)
            val existing = watchStatesMap.value[movie.id]
            val res = repository.upsertWatchState(
                userId = currentUserId,
                movieId = movie.id,
                favorite = nextFav,
                watchedSeconds = existing?.watchedSeconds ?: 0L,
                lastWatchedAtMillis = existing?.lastWatchedAtMillis ?: 0L
            )
            if (res.isSuccess) {
                _toastMessage.value = if (nextFav) "Saved \"${movie.title}\" to My List" else "Removed from My List"
            } else {
                _toastMessage.value = "Updated offline list (will sync when online)"
            }
        }
    }

    fun addCustomMovie(
        rawTitle: String,
        lang: String,
        yearStr: String,
        duration: String,
        rawPosterUrl: String,
        rawVideoUrl: String,
        rawSynopsis: String
    ): Boolean {
        val safeTitle = InputSanitizer.escapeText(rawTitle, 120)
        if (safeTitle.isBlank()) {
            _toastMessage.value = "Please enter a movie title."
            return false
        }
        val cleanVideo = rawVideoUrl.trim()
        if (!InputSanitizer.isSafeWebUrl(cleanVideo)) {
            _toastMessage.value = "Video URL must start with https:// or http://"
            return false
        }
        val cleanPoster = rawPosterUrl.trim().let {
            if (it.isEmpty() || InputSanitizer.isSafeWebUrl(it)) it else ""
        }
        val year = yearStr.trim().toIntOrNull()?.coerceIn(1900, 2100) ?: 2026
        val safeDuration = InputSanitizer.escapeText(duration.ifBlank { "1h 50m" }, 30)
        val safeSynopsis = InputSanitizer.escapeText(
            rawSynopsis.ifBlank { "Family movie added to your VixerMovie personal theater." },
            500
        )
        val mediaType = if (InputSanitizer.isDirectVideoStream(cleanVideo)) "video" else "embed"
        val nowSec = System.currentTimeMillis() / 1000L
        val movie = Movie(
            id = "custom_$nowSec",
            title = InputSanitizer.unescapeDisplay(safeTitle),
            lang = lang,
            year = year,
            duration = InputSanitizer.unescapeDisplay(safeDuration),
            quality = "1080p HD • Custom",
            poster = cleanPoster,
            videoUrl = cleanVideo,
            type = mediaType,
            isNew = true,
            addedAt = nowSec,
            synopsis = InputSanitizer.unescapeDisplay(safeSynopsis),
            actors = "Family Collection",
            premiumOnly = false,
            fallbackResId = MovieSeedCatalog.fallbackDrawableForLanguage(lang)
        )
        viewModelScope.launch {
            val result = repository.addCustomMovie(currentUserId, movie)
            _toastMessage.value = if (result.isSuccess) {
                "\"${movie.title}\" added to catalog!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to save movie."
            }
        }
        return true
    }

    // Watch session & Watch-to-Earn coins
    fun startWatchSession(movie: Movie) {
        activeWatchSessionSeconds = 0
        awardedMilestonesThisSession.clear()
        viewModelScope.launch {
            val existing = watchStatesMap.value[movie.id]
            repository.upsertWatchState(
                userId = currentUserId,
                movieId = movie.id,
                favorite = existing?.favorite ?: localPrefs.value.localFavoriteIds.contains(movie.id),
                watchedSeconds = existing?.watchedSeconds ?: 0L,
                lastWatchedAtMillis = System.currentTimeMillis()
            )
        }
    }

    fun recordWatchTick(movie: Movie, deltaSeconds: Int) {
        activeWatchSessionSeconds += deltaSeconds
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val newTotalMinutes = profile.totalWatchMinutes + (if (activeWatchSessionSeconds % 60 == 0) 1L else 0L)
        val sessionMinutes = activeWatchSessionSeconds / 60

        var newlyEarnedCoins = 0L
        var unlockedLabel: String? = null
        for (milestone in WATCH_MILESTONES) {
            if (sessionMinutes >= milestone.minutesRequired && !awardedMilestonesThisSession.contains(milestone.minutesRequired)) {
                awardedMilestonesThisSession.add(milestone.minutesRequired)
                newlyEarnedCoins += milestone.coinsReward
                unlockedLabel = milestone.label
            }
        }

        if (newlyEarnedCoins > 0L || activeWatchSessionSeconds % 60 == 0) {
            viewModelScope.launch {
                val existing = watchStatesMap.value[movie.id]
                repository.upsertWatchState(
                    userId = currentUserId,
                    movieId = movie.id,
                    favorite = existing?.favorite ?: false,
                    watchedSeconds = (existing?.watchedSeconds ?: 0L) + deltaSeconds,
                    lastWatchedAtMillis = System.currentTimeMillis()
                )
                repository.updateWalletAndLeaderboard(
                    userId = currentUserId,
                    displayName = profile.displayName,
                    newCoinBalance = profile.coinBalance + newlyEarnedCoins,
                    newTotalWatchMinutes = newTotalMinutes,
                    tier = profile.tier,
                    premiumUntilMillis = profile.premiumUntilMillis,
                    lifetimePremium = profile.lifetimePremium,
                    loginStreak = profile.loginStreak,
                    lastCheckInDay = profile.lastCheckInDay,
                    referralCount = profile.referralCount
                )
                if (newlyEarnedCoins > 0L && unlockedLabel != null) {
                    val msg = "+$newlyEarnedCoins Coins earned for $unlockedLabel watched!"
                    _toastMessage.value = msg
                    NotificationHelper.showRewardNotification(appContext, "VixerMovie Coin Drop!", msg, 2001)
                }
            }
        }
    }

    fun claimWatchMilestoneDemo(milestone: WatchMilestone) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.updateWalletAndLeaderboard(
                userId = currentUserId,
                displayName = profile.displayName,
                newCoinBalance = profile.coinBalance + milestone.coinsReward,
                newTotalWatchMinutes = profile.totalWatchMinutes + milestone.minutesRequired,
                tier = profile.tier,
                premiumUntilMillis = profile.premiumUntilMillis,
                lifetimePremium = profile.lifetimePremium,
                loginStreak = profile.loginStreak,
                lastCheckInDay = profile.lastCheckInDay,
                referralCount = profile.referralCount
            )
            if (res.isSuccess) {
                val msg = "+${formatCoins(milestone.coinsReward)} Coins credited (${milestone.label} watch goal)!"
                _toastMessage.value = msg
                NotificationHelper.showRewardNotification(appContext, "Watch-to-Earn Reward", msg, 2002)
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to credit coins"
            }
        }
    }

    fun claimDailyLoginStreak() {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (profile.lastCheckInDay == today) {
            _toastMessage.value = "Today's streak bonus is already claimed!"
            return
        }
        val nextStreak = profile.loginStreak + 1L
        val payout = (100L * nextStreak).coerceAtMost(2500L)
        viewModelScope.launch {
            val res = repository.updateWalletAndLeaderboard(
                userId = currentUserId,
                displayName = profile.displayName,
                newCoinBalance = profile.coinBalance + payout,
                newTotalWatchMinutes = profile.totalWatchMinutes,
                tier = profile.tier,
                premiumUntilMillis = profile.premiumUntilMillis,
                lifetimePremium = profile.lifetimePremium,
                loginStreak = nextStreak,
                lastCheckInDay = today,
                referralCount = profile.referralCount
            )
            if (res.isSuccess) {
                val msg = "Day $nextStreak Streak! +$payout Coins added."
                _toastMessage.value = msg
                NotificationHelper.showRewardNotification(appContext, "Daily Streak Bonus!", msg, 2003)
            }
        }
    }

    fun inviteFriendBonus(friendHandle: String) {
        val clean = friendHandle.trim()
        if (clean.length < 3) {
            _toastMessage.value = "Enter a friend's name or invite code to send invite."
            return
        }
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.updateWalletAndLeaderboard(
                userId = currentUserId,
                displayName = profile.displayName,
                newCoinBalance = profile.coinBalance + 500L,
                newTotalWatchMinutes = profile.totalWatchMinutes,
                tier = profile.tier,
                premiumUntilMillis = profile.premiumUntilMillis,
                lifetimePremium = profile.lifetimePremium,
                loginStreak = profile.loginStreak,
                lastCheckInDay = profile.lastCheckInDay,
                referralCount = profile.referralCount + 1L
            )
            if (res.isSuccess) {
                val msg = "Invited $clean! +500 Referral Coins earned."
                _toastMessage.value = msg
                NotificationHelper.showRewardNotification(appContext, "Referral Reward!", msg, 2004)
            }
        }
    }

    fun redeemShopOffer(offer: ShopOffer) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        if (profile.coinBalance < offer.coinCost) {
            _toastMessage.value = "Need ${formatCoins(offer.coinCost - profile.coinBalance)} more Coins for ${offer.title}."
            return
        }
        viewModelScope.launch {
            val newBalance = profile.coinBalance - offer.coinCost
            val now = System.currentTimeMillis()
            val addedMillis = offer.durationDays * 86_400_000L
            val newPremiumUntil = if (offer.grantsUltraTier && !offer.grantsLifetime) {
                maxOf(profile.premiumUntilMillis, now) + addedMillis
            } else {
                profile.premiumUntilMillis
            }
            val newLifetime = profile.lifetimePremium || offer.grantsLifetime
            val newTier = if (offer.grantsUltraTier || profile.hasActivePremium(now)) "Karma-1.1 ultra" else profile.tier

            val walletRes = repository.updateWalletAndLeaderboard(
                userId = currentUserId,
                displayName = profile.displayName,
                newCoinBalance = newBalance,
                newTotalWatchMinutes = profile.totalWatchMinutes,
                tier = newTier,
                premiumUntilMillis = newPremiumUntil,
                lifetimePremium = newLifetime,
                loginStreak = profile.loginStreak,
                lastCheckInDay = profile.lastCheckInDay,
                referralCount = profile.referralCount
            )
            if (walletRes.isSuccess) {
                repository.recordShopRedemption(
                    userId = currentUserId,
                    itemId = offer.id,
                    itemTitle = offer.title,
                    category = offer.category,
                    coinCost = offer.coinCost
                )
                _toastMessage.value = "Unlocked ${offer.title}!"
            } else {
                _toastMessage.value = walletRes.exceptionOrNull()?.localizedMessage ?: "Redemption failed"
            }
        }
    }

    // OTP & MFA Security logic
    fun requestPhoneOtp(phoneInput: String) {
        val digits = phoneInput.filter { it.isDigit() || it == '+' }
        if (digits.length < 7) {
            _otpUiState.value = _otpUiState.value.copy(
                errorMessage = "Please enter a valid phone number (at least 7 digits)."
            )
            return
        }
        val code = (100000..999999).random().toString()
        val smsBody = "AndroidSoft team: Thanks for use our application your code is $code, valid for 20 minutes."
        _otpUiState.value = OtpUiState(
            phoneNumber = digits,
            codeSent = true,
            generatedCode = code,
            expiresAtMillis = System.currentTimeMillis() + 20 * 60 * 1000L,
            cooldownSeconds = 60,
            failedAttempts = 0,
            requiresPhoneReentry = false,
            isSubmitting = false,
            smsPreviewBanner = smsBody,
            errorMessage = null,
            successMessage = null
        )
        startOtpCooldown()
    }

    private fun startOtpCooldown() {
        viewModelScope.launch {
            while (_otpUiState.value.cooldownSeconds > 0) {
                delay(1000L)
                _otpUiState.value = _otpUiState.value.copy(
                    cooldownSeconds = (_otpUiState.value.cooldownSeconds - 1).coerceAtLeast(0)
                )
            }
        }
    }

    fun verifyOtpCode(enteredCode: String) {
        val current = _otpUiState.value
        if (current.isSubmitting || current.requiresPhoneReentry) return
        viewModelScope.launch {
            _otpUiState.value = current.copy(isSubmitting = true, errorMessage = null)
            delay(450L)
            val now = System.currentTimeMillis()
            if (now > current.expiresAtMillis) {
                _otpUiState.value = _otpUiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "OTP code expired (20-minute validity). Please tap Resend OTP."
                )
                return@launch
            }
            if (enteredCode.trim() == current.generatedCode) {
                val masked = if (current.phoneNumber.length >= 4) {
                    "***-***-" + current.phoneNumber.takeLast(4)
                } else {
                    "Verified"
                }
                val existingMfa = (privateSecurityState.value as? UiState.Success)?.data?.mfaEnabled ?: true
                repository.updatePrivateSecurity(
                    userId = currentUserId,
                    phoneMasked = masked,
                    phoneVerified = true,
                    mfaEnabled = existingMfa,
                    otpAttempts = 0L
                )
                _otpUiState.value = _otpUiState.value.copy(
                    isSubmitting = false,
                    codeSent = false,
                    smsPreviewBanner = null,
                    successMessage = "Phone verified & MFA enabled!"
                )
                _toastMessage.value = "Phone OTP verified by AndroidSoft security!"
            } else {
                val attempts = current.failedAttempts + 1
                val locked = attempts >= 3
                val existing = (privateSecurityState.value as? UiState.Success)?.data
                repository.updatePrivateSecurity(
                    userId = currentUserId,
                    phoneMasked = existing?.phoneMasked ?: "",
                    phoneVerified = existing?.phoneVerified ?: false,
                    mfaEnabled = existing?.mfaEnabled ?: false,
                    otpAttempts = attempts.toLong()
                )
                _otpUiState.value = _otpUiState.value.copy(
                    isSubmitting = false,
                    failedAttempts = attempts,
                    requiresPhoneReentry = locked,
                    codeSent = !locked,
                    errorMessage = if (locked) {
                        "3 failed OTP attempts. Please re-enter your phone number to request a new code."
                    } else {
                        "Invalid OTP code. ${3 - attempts} attempt(s) remaining."
                    }
                )
            }
        }
    }

    fun resetOtpPhoneEntry() {
        _otpUiState.value = OtpUiState()
    }

    fun toggleMfaEnabled(enabled: Boolean) {
        val current = (privateSecurityState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.updatePrivateSecurity(
                userId = currentUserId,
                phoneMasked = current?.phoneMasked ?: "",
                phoneVerified = current?.phoneVerified ?: false,
                mfaEnabled = enabled,
                otpAttempts = current?.otpAttempts ?: 0L
            )
            _toastMessage.value = if (enabled) "Multi-Factor Authentication enabled" else "MFA paused"
        }
    }

    // E2EE Chat & Call Hub
    fun selectChatRoom(roomId: String) {
        _selectedRoomId.value = roomId
    }

    fun createDirectChat(partnerUid: String, title: String) {
        viewModelScope.launch {
            val res = repository.createDirectChatRoom(currentUserId, partnerUid, title)
            if (res.isSuccess) {
                _selectedRoomId.value = res.getOrNull()
                _toastMessage.value = "E2EE channel opened!"
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Unable to create chat"
            }
        }
    }

    fun sendEncryptedText(room: ChatRoomDoc, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val res = repository.sendEncryptedMessage(
                roomId = room.id,
                userId = currentUserId,
                senderName = currentUserDisplayName,
                participantUids = room.participantUids,
                messageType = "text",
                plaintextPayload = clean
            )
            if (res.isFailure) {
                _toastMessage.value = "Failed to send encrypted message."
            }
        }
    }

    fun sendEncryptedPhoto(room: ChatRoomDoc, photoUriString: String, photoLabel: String) {
        viewModelScope.launch {
            val res = repository.sendEncryptedMessage(
                roomId = room.id,
                userId = currentUserId,
                senderName = currentUserDisplayName,
                participantUids = room.participantUids,
                messageType = "photo",
                plaintextPayload = photoUriString,
                mediaName = photoLabel
            )
            if (res.isSuccess) {
                _toastMessage.value = "Encrypted photo shared!"
            }
        }
    }

    fun logEncryptedCall(room: ChatRoomDoc, isVideo: Boolean, durationSec: Int) {
        viewModelScope.launch {
            val type = if (isVideo) "video_call" else "voice_call"
            val summary = if (isVideo) "Encrypted Video Call (${durationSec}s)" else "Encrypted Voice Call (${durationSec}s)"
            repository.sendEncryptedMessage(
                roomId = room.id,
                userId = currentUserId,
                senderName = currentUserDisplayName,
                participantUids = room.participantUids,
                messageType = type,
                plaintextPayload = summary,
                callDurationSec = durationSec.toLong()
            )
        }
    }

    private fun <T> unwrapFirestoreError(error: Throwable, fallback: String): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, fallback, root)
        return UiState.Error(root.localizedMessage ?: fallback)
    }
}

fun formatCoins(coins: Long): String {
    return String.format(Locale.US, "%,d", coins)
}

fun formatCountdown(seconds: Int): String {
    val clamped = seconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.LocalPreferencesStore
import com.example.data.VixerRepository
import com.example.model.Movie
import com.example.model.UiState
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.AddMovieDialog
import com.example.ui.components.MovieDetailsSheet
import com.example.ui.components.VixerStickyHeader
import com.example.ui.home.HomeCatalogScreen
import com.example.ui.player.CinemaPlayerScreen
import com.example.ui.rewards.RewardsAndShopScreen
import com.example.ui.social.SocialAndSecurityScreen
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VixerMovieTheme
import com.example.viewmodel.VixerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

enum class MainNavDestination(val label: String) {
    MOVIES("Movies"),
    REWARDS("Rewards"),
    SOCIAL("Social"),
    SECURITY("Security")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        VixerMovieTheme(largeText = false) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Family Viewer"
        key(uid) {
            val viewModel: VixerViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        VixerViewModel(
                            repository = VixerRepository(db),
                            localStore = LocalPreferencesStore(app),
                            appContext = app,
                            currentUserId = uid,
                            currentUserDisplayName = displayName
                        )
                    }
                }
            )
            VixerMainShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun VixerMainShell(viewModel: VixerViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val securityState by viewModel.privateSecurityState.collectAsStateWithLifecycle()
    val allMovies by viewModel.allCatalogMovies.collectAsStateWithLifecycle()
    val filteredMovies by viewModel.filteredMovies.collectAsStateWithLifecycle()
    val continueWatching by viewModel.continueWatchingMovies.collectAsStateWithLifecycle()
    val languageCounts by viewModel.languageCounts.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val myListOnly by viewModel.myListOnly.collectAsStateWithLifecycle()
    val syncCountdown by viewModel.syncCountdownSeconds.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val isInitialLoading by viewModel.isInitialLoading.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val watchStates by viewModel.watchStatesMap.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val redemptions by viewModel.shopRedemptionsState.collectAsStateWithLifecycle()
    val chatRoomsState by viewModel.chatRoomsState.collectAsStateWithLifecycle()
    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val otpUiState by viewModel.otpUiState.collectAsStateWithLifecycle()

    var currentDest by remember { mutableStateOf(MainNavDestination.MOVIES) }
    var socialInitialTab by remember { mutableIntStateOf(0) }
    var selectedMovieForDetails by remember { mutableStateOf<Movie?>(null) }
    var playingMovie by remember { mutableStateOf<Movie?>(null) }
    var showAddMovieDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val hasActivePremium = profile?.hasActivePremium() == true

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3200L)
            viewModel.clearToast()
        }
    }

    VixerMovieTheme(largeText = localPrefs.largeTextEnabled) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = ObsidianBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    VixerStickyHeader(
                        coinBalance = profile?.coinBalance ?: 0L,
                        myListActive = myListOnly,
                        largeTextActive = localPrefs.largeTextEnabled,
                        onToggleMyList = {
                            currentDest = MainNavDestination.MOVIES
                            viewModel.toggleMyListOnly()
                        },
                        onOpenAddMovie = { showAddMovieDialog = true },
                        onToggleLargeText = { viewModel.toggleLargeText() },
                        onOpenWallet = { currentDest = MainNavDestination.REWARDS },
                        onOpenAbout = { showAboutDialog = true }
                    )
                },
                bottomBar = {
                    if (!useRail && playingMovie == null) {
                        NavigationBar(
                            containerColor = ElevatedSurface,
                            contentColor = TextPrimary
                        ) {
                            MainNavDestination.entries.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentDest == dest,
                                    onClick = {
                                        if (dest == MainNavDestination.SOCIAL) socialInitialTab = 0
                                        if (dest == MainNavDestination.SECURITY) socialInitialTab = 1
                                        currentDest = dest
                                    },
                                    icon = { Icon(iconForDest(dest), contentDescription = dest.label) },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CrimsonAccent,
                                        selectedTextColor = CrimsonAccent,
                                        indicatorColor = CrimsonAccent.copy(alpha = 0.16f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && playingMovie == null) {
                        NavigationRail(
                            containerColor = ElevatedSurface,
                            contentColor = TextPrimary,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MainNavDestination.entries.forEach { dest ->
                                NavigationRailItem(
                                    selected = currentDest == dest,
                                    onClick = {
                                        if (dest == MainNavDestination.SOCIAL) socialInitialTab = 0
                                        if (dest == MainNavDestination.SECURITY) socialInitialTab = 1
                                        currentDest = dest
                                    },
                                    icon = { Icon(iconForDest(dest), contentDescription = dest.label) },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CrimsonAccent,
                                        selectedTextColor = CrimsonAccent,
                                        indicatorColor = CrimsonAccent.copy(alpha = 0.16f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when (currentDest) {
                            MainNavDestination.MOVIES -> HomeCatalogScreen(
                                allMovies = allMovies,
                                filteredMovies = filteredMovies,
                                continueWatching = continueWatching,
                                languageCounts = languageCounts,
                                selectedLanguage = selectedLanguage,
                                searchQuery = searchQuery,
                                sortOption = sortOption,
                                syncCountdownSeconds = syncCountdown,
                                lastSyncMillis = localPrefs.lastSyncMillis,
                                isSyncing = isSyncing,
                                isInitialLoading = isInitialLoading,
                                isOnline = isOnline,
                                hasActivePremium = hasActivePremium,
                                isFavoriteCheck = { movieId ->
                                    watchStates[movieId]?.favorite == true ||
                                        localPrefs.localFavoriteIds.contains(movieId)
                                },
                                onSelectLanguage = viewModel::selectLanguage,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSortChange = viewModel::updateSortOption,
                                onSyncNow = { viewModel.triggerFeedSync(manual = true) },
                                onResetFilters = viewModel::resetAllFilters,
                                onMovieClick = { selectedMovieForDetails = it },
                                onWatchNow = { movie ->
                                    if (movie.premiumOnly && !hasActivePremium) {
                                        selectedMovieForDetails = movie
                                    } else {
                                        playingMovie = movie
                                    }
                                },
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            MainNavDestination.REWARDS -> RewardsAndShopScreen(
                                profileState = profileState,
                                leaderboardState = leaderboardState,
                                redemptions = redemptions,
                                onClaimDailyStreak = viewModel::claimDailyLoginStreak,
                                onInviteFriend = viewModel::inviteFriendBonus,
                                onRedeemOffer = viewModel::redeemShopOffer,
                                onClaimMilestoneDemo = viewModel::claimWatchMilestoneDemo,
                                onNotifyMessage = viewModel::showToast
                            )

                            MainNavDestination.SOCIAL,
                            MainNavDestination.SECURITY -> SocialAndSecurityScreen(
                                currentUserId = viewModel.currentUserId,
                                initialTab = socialInitialTab,
                                chatRoomsState = chatRoomsState,
                                selectedRoomId = selectedRoomId,
                                messagesState = messagesState,
                                securityState = securityState,
                                otpUiState = otpUiState,
                                onSelectRoom = viewModel::selectChatRoom,
                                onCreateDirectRoom = viewModel::createDirectChat,
                                onSendMessage = viewModel::sendEncryptedText,
                                onSendPhoto = viewModel::sendEncryptedPhoto,
                                onLogCall = viewModel::logEncryptedCall,
                                onRequestOtp = viewModel::requestPhoneOtp,
                                onVerifyOtp = viewModel::verifyOtpCode,
                                onResetOtpPhone = viewModel::resetOtpPhoneEntry,
                                onToggleMfa = viewModel::toggleMfaEnabled,
                                onNotify = viewModel::showToast
                            )
                        }
                    }
                }
            }

            // Movie Details Preview Sheet
            selectedMovieForDetails?.let { movie ->
                MovieDetailsSheet(
                    movie = movie,
                    isFavorite = viewModel.isMovieFavorite(movie.id),
                    isLocked = movie.premiumOnly && !hasActivePremium,
                    onDismiss = { selectedMovieForDetails = null },
                    onPlay = {
                        selectedMovieForDetails = null
                        playingMovie = movie
                    },
                    onUnlockPremium = {
                        selectedMovieForDetails = null
                        currentDest = MainNavDestination.REWARDS
                        viewModel.showToast("Unlock Karma-1.1 ultra in the Coin Shop!")
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(movie) },
                    onCopiedLink = { viewModel.showToast("Movie link copied!") }
                )
            }

            // Full-Screen Cinema Player Overlay
            playingMovie?.let { activeMovie ->
                val sameLangRecs = remember(activeMovie.id, allMovies) {
                    allMovies.filter { it.id != activeMovie.id && it.lang.equals(activeMovie.lang, ignoreCase = true) }
                        .ifEmpty { allMovies.filter { it.id != activeMovie.id } }
                        .take(3)
                }
                CinemaPlayerScreen(
                    movie = activeMovie,
                    recommendedSameLang = sameLangRecs,
                    onClose = { playingMovie = null },
                    onSelectMovie = { next ->
                        if (next.premiumOnly && !hasActivePremium) {
                            playingMovie = null
                            selectedMovieForDetails = next
                        } else {
                            playingMovie = next
                        }
                    },
                    onStartWatchSession = viewModel::startWatchSession,
                    onWatchTick = viewModel::recordWatchTick
                )
            }

            if (showAddMovieDialog) {
                AddMovieDialog(
                    onDismiss = { showAddMovieDialog = false },
                    onAddMovie = viewModel::addCustomMovie
                )
            }

            if (showAboutDialog) {
                AboutAppDialog(
                    activeTier = if (hasActivePremium) "Karma-1.1 ultra" else "Karma-1.0",
                    onDismiss = { showAboutDialog = false },
                    onOpenSecurity = {
                        socialInitialTab = 1
                        currentDest = MainNavDestination.SECURITY
                    },
                    onResetFeed = viewModel::resetFeedData,
                    onSignOut = {
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            }

            // Non-intrusive Sync & Reward Toast Banner
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 78.dp, start = 20.dp, end = 20.dp)
            ) {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.7f)),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = EmeraldLive,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.width(8.dp)
                        ) {}
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun iconForDest(dest: MainNavDestination) = when (dest) {
    MainNavDestination.MOVIES -> Icons.Filled.Movie
    MainNavDestination.REWARDS -> Icons.Filled.EmojiEvents
    MainNavDestination.SOCIAL -> Icons.Filled.Chat
    MainNavDestination.SECURITY -> Icons.Filled.Security
}

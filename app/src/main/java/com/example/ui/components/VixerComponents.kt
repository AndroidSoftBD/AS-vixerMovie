package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.auth.VixerEmblem
import com.example.model.LanguageCategory
import com.example.model.Movie
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ElevatedSurfaceVariant
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatCountdown
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VixerStickyHeader(
    coinBalance: Long,
    myListActive: Boolean,
    largeTextActive: Boolean,
    onToggleMyList: () -> Unit,
    onOpenAddMovie: () -> Unit,
    onToggleLargeText: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAbout: () -> Unit
) {
    Surface(
        color = ObsidianBackground.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VixerEmblem(modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "VixerMovie",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "v1.M001.alpha | UI 1.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanHighlight
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onOpenWallet,
                        color = AmberCoin.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberCoin.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_coin_wallet")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = "Coin wallet",
                                tint = AmberCoin,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = formatCoins(coinBalance),
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberCoin,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier.testTag("about_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "About VixerMovie",
                            tint = TextSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderActionChip(
                    selected = myListActive,
                    icon = if (myListActive) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    label = "My List",
                    onClick = onToggleMyList,
                    testTag = "my_list_toggle"
                )
                HeaderActionChip(
                    selected = false,
                    icon = Icons.Filled.Add,
                    label = "+ Add Movie",
                    onClick = onOpenAddMovie,
                    testTag = "add_movie_button"
                )
                HeaderActionChip(
                    selected = largeTextActive,
                    icon = Icons.Filled.FormatSize,
                    label = "A+ Large Text",
                    onClick = onToggleLargeText,
                    testTag = "large_text_toggle"
                )
            }
        }
    }
}

@Composable
private fun HeaderActionChip(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = if (selected) CrimsonAccent.copy(alpha = 0.22f) else ElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) CrimsonAccent else BorderSubtle),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CrimsonAccent else CyanHighlight,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AutoSyncStatusBar(
    countdownSeconds: Int,
    lastSyncMillis: Long,
    isSyncing: Boolean,
    onSyncNow: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "spin_angle"
    )

    val lastUpdatedStr = remember(lastSyncMillis) {
        if (lastSyncMillis <= 0L) "Ready"
        else SimpleDateFormat("hh:mm a", Locale.US).format(Date(lastSyncMillis))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = ElevatedSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(EmeraldLive.copy(alpha = pulseAlpha))
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Auto-Sync: Updates every 5 minutes",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Next in ${formatCountdown(countdownSeconds)} • Last updated: $lastUpdatedStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onSyncNow,
                enabled = !isSyncing,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyanHighlight.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sync_now_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Sync,
                    contentDescription = "Sync now",
                    tint = CyanHighlight,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(if (isSyncing) spinAngle else 0f)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSyncing) "Syncing" else "Sync Now",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanHighlight
                )
            }
        }
    }
}

@Composable
fun FeaturedHeroBanner(
    movies: List<Movie>,
    onWatchNow: (Movie) -> Unit,
    onOpenDetails: (Movie) -> Unit
) {
    if (movies.isEmpty()) return
    val featured = remember(movies) { movies.take(5) }
    var activeIndex by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(featured.size, isPaused) {
        if (featured.size > 1 && !isPaused) {
            while (true) {
                delay(15_000L)
                activeIndex = (activeIndex + 1) % featured.size
            }
        }
    }

    val safeIndex = activeIndex.coerceIn(0, featured.lastIndex)
    val movie = featured[safeIndex]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPaused = true
                        tryAwaitRelease()
                        isPaused = false
                    },
                    onTap = { onOpenDetails(movie) }
                )
            }
            .testTag("featured_hero_banner"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_family_cinema_1796534365181),
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBackground.copy(alpha = 0.15f),
                                ObsidianBackground.copy(alpha = 0.65f),
                                ObsidianBackground.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CyanHighlight.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CyanHighlight.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = movie.lang,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${movie.year} • ${movie.duration}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = movie.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { onWatchNow(movie) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_watch_now_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Watch Now", style = MaterialTheme.typography.labelLarge)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        featured.forEachIndexed { idx, _ ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == safeIndex) 18.dp else 8.dp, 8.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == safeIndex) CrimsonAccent else TextSecondary.copy(alpha = 0.4f))
                                    .clickable { activeIndex = idx }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoviePosterImage(
    movie: Movie,
    modifier: Modifier = Modifier
) {
    val isRemote = movie.poster.startsWith("http://") || movie.poster.startsWith("https://")
    if (isRemote) {
        SubcomposeAsyncImage(
            model = movie.poster,
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            error = {
                FallbackPosterCard(movie = movie, modifier = Modifier.fillMaxSize())
            },
            loading = {
                FallbackPosterCard(movie = movie, modifier = Modifier.fillMaxSize())
            }
        )
    } else {
        FallbackPosterCard(movie = movie, modifier = modifier)
    }
}

@Composable
private fun FallbackPosterCard(movie: Movie, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = movie.fallbackResId),
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianBackground.copy(alpha = 0.55f))
                    )
                )
        )
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    isFavorite: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("movie_card_${movie.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (movie.isNew) CyanHighlight.copy(alpha = 0.55f) else BorderSubtle
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                MoviePosterImage(movie = movie, modifier = Modifier.fillMaxSize())

                // Top-left language pill
                Surface(
                    color = ObsidianBackground.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = movie.lang,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanHighlight,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Top-right NEW or Karma-1.1 lock badge
                if (movie.isNew) {
                    Surface(
                        color = CrimsonAccent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else if (isLocked) {
                    Surface(
                        color = AmberCoin.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Karma-1.1 ultra",
                                tint = ObsidianBackground,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "ULTRA",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBackground,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Quick favorite heart toggle (bottom-right, 48dp touch area)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .background(ObsidianBackground.copy(alpha = 0.7f), CircleShape)
                        .testTag("fav_toggle_${movie.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from My List" else "Add to My List",
                        tint = if (isFavorite) CrimsonAccent else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.year} • ${movie.duration}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ShimmerMovieGridSkeleton(columns: Int) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(columns) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElevatedSurfaceVariant.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailsSheet(
    movie: Movie,
    isFavorite: Boolean,
    isLocked: Boolean,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onUnlockPremium: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopiedLink: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MoviePosterImage(
                    movie = movie,
                    modifier = Modifier
                        .width(105.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MicroBadge(text = movie.lang, color = CyanHighlight)
                        MicroBadge(text = "${movie.year}", color = TextSecondary)
                    }
                    MicroBadge(text = movie.quality, color = EmeraldLive)
                    Text(
                        text = "Duration: ${movie.duration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (movie.actors.isNotBlank()) {
                        Text(
                            text = "Cast: ${movie.actors}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = movie.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(movie.videoUrl))
                        onCopiedLink()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Link")
                }
                OutlinedButton(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) CrimsonAccent else TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isFavorite) "Saved" else "My List")
                }
            }

            if (isLocked) {
                Button(
                    onClick = onUnlockPremium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberCoin,
                        contentColor = ObsidianBackground
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock with Karma-1.1 ultra", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("details_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Play Full-Screen Cinema", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun MicroBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AddMovieDialog(
    onDismiss: () -> Unit,
    onAddMovie: (title: String, lang: String, year: String, duration: String, posterUrl: String, videoUrl: String, synopsis: String) -> Boolean
) {
    var title by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf(LanguageCategory.BANGLA.label) }
    var year by remember { mutableStateOf("2026") }
    var duration by remember { mutableStateOf("1h 50m") }
    var posterUrl by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4") }
    var synopsis by remember { mutableStateOf("") }

    val langs = remember { LanguageCategory.entries.filter { it != LanguageCategory.ALL }.map { it.label } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        title = { Text("Add Family Movie", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Movie Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Language", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    langs.forEach { lang ->
                        FilterChip(
                            selected = selectedLang == lang,
                            onClick = { selectedLang = lang },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonAccent,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Year") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Video Stream URL (.mp4 / embed)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = posterUrl,
                    onValueChange = { posterUrl = it },
                    label = { Text("Poster Image URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Short Synopsis (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onAddMovie(title, selectedLang, year, duration, posterUrl, videoUrl, synopsis)) {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent)
            ) {
                Text("Save Movie")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun AboutAppDialog(
    activeTier: String,
    onDismiss: () -> Unit,
    onOpenSecurity: () -> Unit,
    onResetFeed: () -> Unit,
    onSignOut: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VixerEmblem(modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("VixerMovie", style = MaterialTheme.typography.titleLarge)
                    Surface(
                        color = CyanHighlight.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Alpha Preview Build — 1.M001.alpha",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AboutInfoRow("Package ID", "com.androidsoft.vixermovie.bd")
                AboutInfoRow("Version", "1.M001.alpha (Code 1)")
                AboutInfoRow("Design System", "UI 1.0")
                AboutInfoRow("Engine Models", "Karma-1.0 / Karma-1.1 ultra")
                AboutInfoRow("Your Tier", activeTier)
                AboutInfoRow("Studio", "Powered by AndroidSoft")

                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenSecurity()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = CyanHighlight)
                    Spacer(Modifier.width(8.dp))
                    Text("Account Security & Phone OTP")
                }
                OutlinedButton(
                    onClick = {
                        onResetFeed()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = AmberCoin)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset Feed Data")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, tint = CrimsonAccent)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = CrimsonAccent)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextPrimary)
            }
        }
    )
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}

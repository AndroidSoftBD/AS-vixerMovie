package com.example.ui.player

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.model.Movie
import com.example.security.InputSanitizer
import com.example.ui.components.MoviePosterImage
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.VixerViewModel
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatCountdown
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun CinemaPlayerScreen(
    movie: Movie,
    recommendedSameLang: List<Movie>,
    onClose: () -> Unit,
    onSelectMovie: (Movie) -> Unit,
    onStartWatchSession: (Movie) -> Unit,
    onWatchTick: (Movie, Int) -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    var sessionSeconds by remember(movie.id) { mutableIntStateOf(0) }
    var playbackError by remember(movie.id) { mutableStateOf<String?>(null) }
    var retryCounter by remember(movie.id) { mutableIntStateOf(0) }

    val isDirectStream = remember(movie.videoUrl, movie.type) {
        movie.type == "video" || InputSanitizer.isDirectVideoStream(movie.videoUrl)
    }

    LaunchedEffect(movie.id) {
        sessionSeconds = 0
        onStartWatchSession(movie)
        while (true) {
            delay(1000L)
            sessionSeconds += 1
            onWatchTick(movie, 1)
        }
    }

    val nextMilestone = remember(sessionSeconds) {
        val mins = sessionSeconds / 60
        VixerViewModel.WATCH_MILESTONES.firstOrNull { mins < it.minutesRequired }
            ?: VixerViewModel.WATCH_MILESTONES.last()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cinema_player_screen"),
        color = ObsidianBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top control bar: active title, language badge, watermark, large red Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElevatedSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = CyanHighlight.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = movie.lang,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanHighlight,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "VixerMovie 1.M001.alpha • Session ${formatCountdown(sessionSeconds)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("player_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close player", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Video / Embed Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (playbackError != null) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = playbackError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = {
                                playbackError = null
                                retryCounter++
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Retry Stream")
                        }
                    }
                } else if (isDirectStream && InputSanitizer.isSafeWebUrl(movie.videoUrl)) {
                    ExoVideoPlayerBox(
                        url = movie.videoUrl,
                        retryKey = retryCounter,
                        onError = { playbackError = it }
                    )
                } else if (InputSanitizer.isSafeWebUrl(movie.videoUrl)) {
                    EmbedWebViewBox(
                        url = movie.videoUrl,
                        retryKey = retryCounter,
                        onError = { playbackError = it }
                    )
                } else {
                    Text(
                        text = "Invalid or unsupported video URL.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Subtle watermark overlay
                Surface(
                    color = ObsidianBackground.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "VixerMovie 1.M001.alpha",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary.copy(alpha = 0.78f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Watch-to-Earn Live Bar + 3 Recommended Movies from Same Language
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(1.dp, AmberCoin.copy(alpha = 0.4f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Stars, contentDescription = null, tint = AmberCoin)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Watch-to-Earn Progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Next: +${formatCoins(nextMilestone.coinsReward)} Coins",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberCoin,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val progress = (sessionSeconds.toFloat() / (nextMilestone.minutesRequired * 60f)).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = AmberCoin,
                            trackColor = BorderSubtle
                        )
                        Text(
                            text = "Goal: ${nextMilestone.label} watched (${formatCountdown(sessionSeconds)} elapsed)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = movie.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Text(
                    text = "More ${movie.lang} Movies Recommended",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recommendedSameLang.take(3).forEach { rec ->
                        Card(
                            onClick = { onSelectMovie(rec) },
                            colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                            border = BorderStroke(1.dp, BorderSubtle),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MoviePosterImage(
                                    movie = rec,
                                    modifier = Modifier
                                        .width(56.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rec.lang} • ${rec.year} • ${rec.duration}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "Play",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExoVideoPlayerBox(
    url: String,
    retryKey: Int,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val player = remember(url, retryKey) {
        ExoPlayer.Builder(context).build().apply {
            volume = 1.0f // Unmuted by default
            setMediaItem(MediaItem.fromUri(url))
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                onError("Unable to stream video right now. Check your connection and tap Retry.")
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = true
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                this.player = player
            }
        },
        update = { it.player = player },
        modifier = Modifier.fillMaxSize()
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbedWebViewBox(
    url: String,
    retryKey: Int,
    onError: (String) -> Unit
) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            onError("Embedded video failed to load. Please retry.")
                        }
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (retryKey > 0) webView.loadUrl(url)
        },
        modifier = Modifier.fillMaxSize()
    )
}

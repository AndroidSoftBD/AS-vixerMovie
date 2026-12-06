package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LanguageCategory
import com.example.model.Movie
import com.example.model.SortOption
import com.example.ui.components.AutoSyncStatusBar
import com.example.ui.components.FeaturedHeroBanner
import com.example.ui.components.MovieCard
import com.example.ui.components.ShimmerMovieGridSkeleton
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeCatalogScreen(
    allMovies: List<Movie>,
    filteredMovies: List<Movie>,
    continueWatching: List<Movie>,
    languageCounts: Map<LanguageCategory, Int>,
    selectedLanguage: LanguageCategory,
    searchQuery: String,
    sortOption: SortOption,
    syncCountdownSeconds: Int,
    lastSyncMillis: Long,
    isSyncing: Boolean,
    isInitialLoading: Boolean,
    isOnline: Boolean,
    hasActivePremium: Boolean,
    isFavoriteCheck: (String) -> Boolean,
    onSelectLanguage: (LanguageCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onSyncNow: () -> Unit,
    onResetFilters: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onWatchNow: (Movie) -> Unit,
    onToggleFavorite: (Movie) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showBackToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 || listState.firstVisibleItemScrollOffset > 400 }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 1000.dp -> 5
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        val chunkedRows = remember(filteredMovies, columns) {
            filteredMovies.chunked(columns)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Offline detection banner
            if (!isOnline) {
                item {
                    Surface(
                        color = AmberCoin.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AmberCoin.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = AmberCoin)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(id = R.string.offline_banner_text),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // 5-Minute Auto-Sync Live Pill
            item {
                AutoSyncStatusBar(
                    countdownSeconds = syncCountdownSeconds,
                    lastSyncMillis = lastSyncMillis,
                    isSyncing = isSyncing,
                    onSyncNow = onSyncNow
                )
            }

            // Featured Hero Showcase
            item {
                FeaturedHeroBanner(
                    movies = allMovies,
                    onWatchNow = onWatchNow,
                    onOpenDetails = onMovieClick
                )
            }

            // Continue Watching Shelf (up to 6 most recently watched)
            if (continueWatching.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Continue Watching",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(continueWatching, key = { "cw_${it.id}" }) { movie ->
                                MovieCard(
                                    movie = movie,
                                    isFavorite = isFavoriteCheck(movie.id),
                                    isLocked = movie.premiumOnly && !hasActivePremium,
                                    onClick = { onWatchNow(movie) },
                                    onToggleFavorite = { onToggleFavorite(movie) },
                                    modifier = Modifier.width(148.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Language Filter Bar, Search & Sort Selector
            stickyHeader {
                Surface(
                    color = ObsidianBackground.copy(alpha = 0.96f),
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Horizontally scrollable pill tabs for all 9 categories with live counts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageCategory.entries.forEach { cat ->
                                val selected = selectedLanguage == cat
                                val count = languageCounts[cat] ?: 0
                                Surface(
                                    onClick = { onSelectLanguage(cat) },
                                    color = if (selected) CrimsonAccent else ElevatedSurface,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) CrimsonAccent else BorderSubtle
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("lang_pill_${cat.label.lowercase()}")
                                ) {
                                    Text(
                                        text = "${cat.label} ($count)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else TextPrimary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        // Live Search Bar + Sort Dropdown
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                placeholder = { Text("Search title, actor, language...") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, contentDescription = "Search", tint = CyanHighlight)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onSearchChange("") },
                                            modifier = Modifier.testTag("search_clear_button")
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ElevatedSurface,
                                    unfocusedContainerColor = ElevatedSurface,
                                    focusedBorderColor = CyanHighlight,
                                    unfocusedBorderColor = BorderSubtle
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("movie_search_input")
                            )

                            SortSelectorDropdown(
                                current = sortOption,
                                onSelect = onSortChange
                            )
                        }
                    }
                }
            }

            // Shimmer Skeleton during initial paint or active manual sync
            if (isInitialLoading || isSyncing) {
                item {
                    ShimmerMovieGridSkeleton(columns = columns)
                }
            } else if (filteredMovies.isEmpty()) {
                // Polite Empty State with "Show All Movies" reset button
                item {
                    Surface(
                        color = ElevatedSurface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MovieFilter,
                                contentDescription = null,
                                tint = CyanHighlight,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "No matching movies found",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Try clearing your search filter or switching back to all 8 cinema languages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onResetFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("show_all_movies_button")
                            ) {
                                Text(stringResource(id = R.string.show_all_movies))
                            }
                        }
                    }
                }
            } else {
                // Responsive Movie Grid Rows (2 on mobile, 3-4 on tablet, 5+ on desktop)
                items(chunkedRows, key = { row -> row.joinToString("_") { it.id } }) { rowMovies ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowMovies.forEach { movie ->
                            MovieCard(
                                movie = movie,
                                isFavorite = isFavoriteCheck(movie.id),
                                isLocked = movie.premiumOnly && !hasActivePremium,
                                onClick = { onMovieClick(movie) },
                                onToggleFavorite = { onToggleFavorite(movie) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowMovies.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Minimalist Obsidian Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(id = R.string.footer_text),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Floating Back-to-Top button after scrolling
        AnimatedVisibility(
            visible = showBackToTop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    scope.launch { listState.animateScrollToItem(0) }
                },
                containerColor = CrimsonAccent,
                contentColor = Color.White,
                modifier = Modifier.testTag("back_to_top_fab")
            ) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = "Back to top")
            }
        }
    }
}

@Composable
private fun SortSelectorDropdown(
    current: SortOption,
    onSelect: (SortOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("sort_selector_button")
        ) {
            Text(
                text = current.label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Sort options", tint = CyanHighlight)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(ElevatedSurface)
        ) {
            SortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            color = if (option == current) CyanHighlight else TextPrimary
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

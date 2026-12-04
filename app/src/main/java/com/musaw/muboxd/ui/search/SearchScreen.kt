package com.musaw.muboxd.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.SearchResult
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.EmptyState
import com.musaw.muboxd.ui.components.InlineError
import com.musaw.muboxd.ui.components.PosterImage
import com.musaw.muboxd.util.libraryKey

@Composable
fun SearchScreen(
    hasCredentials: Boolean,
    onBack: () -> Unit,
    viewModel: SearchViewModel,
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val savedKeys by viewModel.libraryKeys.collectAsStateWithLifecycle()

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            TextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                placeholder = { Text("Search movies and TV") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                supportingText = if (viewModel.noteRating != null) {
                    {
                        Text("From your offline note · rated ${viewModel.noteRating}/10")
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    null
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }

        if (!hasCredentials) {
            MissingCredentialCard()
            return@Column
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SearchFilter.entries.forEach { filter ->
                FilterChip(
                    selected = viewModel.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        val visible = results.filter { result ->
            when (viewModel.filter) {
                SearchFilter.ALL -> true
                SearchFilter.MOVIES -> result.type == MediaType.MOVIE
                SearchFilter.TV -> result.type == MediaType.TV
            }
        }

        Box(Modifier.fillMaxSize()) {
            when {
                viewModel.loading && results.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 48.dp)
                            .size(28.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp,
                    )
                }

                viewModel.error != null -> {
                    InlineError(
                        message = viewModel.error.orEmpty(),
                        modifier = Modifier.padding(16.dp),
                    )
                }

                query.trim().length < 2 -> {
                    EmptyState(
                        icon = Icons.Filled.Search,
                        title = "Search TMDB",
                        message = "Type at least two characters. Results can be added straight to your watchlist or marked watched.",
                    )
                }

                visible.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Filled.Search,
                        title = "No results",
                        message = "Nothing matched \"${query.trim()}\" with this filter.",
                    )
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    ) {
                        items(visible, key = { "${it.type.name}:${it.tmdbId}" }) { result ->
                            SearchRow(
                                result = result,
                                inLibrary = libraryKey(result.tmdbId, result.type.name) in savedKeys,
                                onSave = { status -> viewModel.save(result, status) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(
    result: SearchResult,
    inLibrary: Boolean,
    onSave: (WatchStatus) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterImage(
            path = result.posterPath,
            title = result.title,
            width = 185,
            modifier = Modifier
                .width(52.dp)
                .height(78.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(
                    result.year?.toString(),
                    if (result.type == MediaType.MOVIE) "Movie" else "TV",
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (result.overview.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = result.overview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (inLibrary) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Already saved",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            IconButton(onClick = { onSave(WatchStatus.WATCHLIST) }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add to watchlist",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = { onSave(WatchStatus.WATCHED) }) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Mark as watched",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MissingCredentialCard() {
    Card(
        modifier = Modifier.padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("TMDB credential missing", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Open local.properties in the project root, set TMDB_TOKEN to your TMDB " +
                    "v4 Read Access Token (or v3 API key), then rebuild and reinstall. " +
                    "Your library and ratings live on this device and are unaffected.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

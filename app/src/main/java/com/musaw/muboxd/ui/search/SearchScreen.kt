package com.musaw.muboxd.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.SearchResult
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.CircleIconButton
import com.musaw.muboxd.ui.components.EmptyState
import com.musaw.muboxd.ui.components.InlineError
import com.musaw.muboxd.ui.components.PosterImage
import com.musaw.muboxd.ui.components.TonalIconButton
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.ui.theme.AmberSoft
import com.musaw.muboxd.ui.theme.Hairline
import com.musaw.muboxd.ui.theme.HairlineSoft
import com.musaw.muboxd.ui.theme.OnPrimaryInk
import com.musaw.muboxd.ui.theme.SurfaceHigh
import com.musaw.muboxd.ui.theme.SurfaceRaised
import com.musaw.muboxd.ui.theme.TextMuted
import com.musaw.muboxd.ui.theme.TextPrimary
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
    var searchFocused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                containerColor = SurfaceRaised,
                borderColor = Hairline,
            )
            Spacer(Modifier.width(4.dp))
            val fieldShape = RoundedCornerShape(12.dp)
            TextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onFocusChanged { searchFocused = it.isFocused }
                    .border(
                        width = 1.dp,
                        color = if (searchFocused) Amber.copy(alpha = 0.65f) else Hairline,
                        shape = fieldShape,
                    ),
                placeholder = {
                    Text(
                        text = "Search movies and TV",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true,
                shape = fieldShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = if (searchFocused) Amber else TextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                } else {
                    null
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceRaised,
                    unfocusedContainerColor = SurfaceRaised,
                    disabledContainerColor = SurfaceRaised,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedPlaceholderColor = TextMuted,
                    unfocusedPlaceholderColor = TextMuted,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = Amber,
                    focusedLeadingIconColor = Amber,
                    unfocusedLeadingIconColor = TextMuted,
                    focusedTrailingIconColor = TextMuted,
                    unfocusedTrailingIconColor = TextMuted,
                ),
            )
        }

        if (viewModel.noteRating != null) {
            NoteCaption(viewModel.noteRating)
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
                SearchFilterChip(
                    label = filter.label,
                    selected = viewModel.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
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
                            .size(26.dp),
                        color = Amber,
                        strokeWidth = 2.5.dp,
                    )
                }

                viewModel.error != null -> {
                    InlineError(
                        message = viewModel.error.orEmpty(),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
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
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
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
private fun NoteCaption(rating: Int) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 4.dp)
            .clip(shape)
            .background(Amber.copy(alpha = 0.10f))
            .border(1.dp, Amber.copy(alpha = 0.25f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(Amber),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "From your offline note · rated $rating/10",
            style = MaterialTheme.typography.labelSmall,
            color = AmberSoft,
        )
    }
}

@Composable
private fun SearchFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(shape)
                .background(if (selected) Amber else SurfaceRaised)
                .border(1.dp, if (selected) Amber else Hairline, shape)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) OnPrimaryInk else TextMuted,
            )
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
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterImage(
            path = result.posterPath,
            title = result.title,
            width = 185,
            modifier = Modifier
                .width(56.dp)
                .height(84.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, HairlineSoft, RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = buildAnnotatedString {
                    val year = result.year
                    if (year != null) {
                        append(year.toString())
                        append(" · ")
                    }
                    withStyle(SpanStyle(color = Amber, fontWeight = FontWeight.SemiBold)) {
                        append(if (result.type == MediaType.MOVIE) "Movie" else "TV")
                    }
                },
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
            )
            if (result.overview.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = result.overview,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (inLibrary) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Amber.copy(alpha = 0.14f))
                        .border(1.dp, Amber.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Already saved",
                        tint = Amber,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                TonalIconButton(
                    icon = Icons.Filled.Add,
                    contentDescription = "Add to watchlist",
                    onClick = { onSave(WatchStatus.WATCHLIST) },
                    tint = Amber,
                    containerColor = Amber.copy(alpha = 0.12f),
                    borderColor = Amber.copy(alpha = 0.28f),
                )
                TonalIconButton(
                    icon = Icons.Filled.Check,
                    contentDescription = "Mark as watched",
                    onClick = { onSave(WatchStatus.WATCHED) },
                    tint = TextMuted,
                    containerColor = SurfaceHigh,
                    borderColor = Hairline,
                )
            }
        }
    }
}

@Composable
private fun MissingCredentialCard() {
    val shape = RoundedCornerShape(14.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("TMDB credential missing", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Open local.properties in the project root, set TMDB_TOKEN to your TMDB " +
                    "v4 Read Access Token (or v3 API key), then rebuild and reinstall. " +
                    "Your library and ratings live on this device and are unaffected.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
        }
    }
}

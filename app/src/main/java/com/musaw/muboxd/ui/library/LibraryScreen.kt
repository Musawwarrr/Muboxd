package com.musaw.muboxd.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.musaw.muboxd.R
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.EmptyState
import com.musaw.muboxd.ui.components.PosterCard
import com.musaw.muboxd.ui.components.SegmentedSwitch
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.ui.theme.OnPrimaryInk
import com.musaw.muboxd.ui.theme.TextMuted

@Composable
fun LibraryScreen(
    type: MediaType,
    items: List<MediaItem>,
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    var status by rememberSaveable { mutableStateOf(WatchStatus.WATCHLIST) }

    val forType = remember(items, type) { items.filter { it.type == type } }
    val watched = remember(forType) { forType.filter { it.status == WatchStatus.WATCHED } }
    val watchlist = remember(forType) { forType.filter { it.status == WatchStatus.WATCHLIST } }
    val shown = if (status == WatchStatus.WATCHED) watched else watchlist

    val title = if (type == MediaType.MOVIE) "Movies" else "TV Series"

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Amber, fontWeight = FontWeight.SemiBold)) {
                            append(watchlist.size.toString())
                        }
                        append(" in watchlist · ")
                        withStyle(SpanStyle(color = Amber, fontWeight = FontWeight.SemiBold)) {
                            append(watched.size.toString())
                        }
                        append(" watched")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }

            SegmentedSwitch(
                options = listOf("Watchlist", "Watched"),
                selectedIndex = if (status == WatchStatus.WATCHLIST) 0 else 1,
                onSelect = { index ->
                    status = if (index == 0) WatchStatus.WATCHLIST else WatchStatus.WATCHED
                },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
            )

            if (shown.isEmpty()) {
                EmptyState(
                    icon = if (type == MediaType.MOVIE) {
                        ImageVector.vectorResource(R.drawable.ic_movies)
                    } else {
                        ImageVector.vectorResource(R.drawable.ic_tv)
                    },
                    title = if (status == WatchStatus.WATCHED) {
                        if (type == MediaType.MOVIE) "No movies watched yet" else "No shows watched yet"
                    } else {
                        "Your watchlist is empty"
                    },
                    message = if (status == WatchStatus.WATCHED) {
                        "Tap Add to search TMDB and save something you have seen."
                    } else {
                        "Tap Add to search TMDB and queue something up."
                    },
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    items(shown, key = { it.id }) { item ->
                        PosterCard(item = item, onClick = { onOpen(item.id) })
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            shape = RoundedCornerShape(50),
            containerColor = Amber,
            contentColor = OnPrimaryInk,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
            ),
            icon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.height(20.dp)) },
            text = { Text("Add", style = MaterialTheme.typography.labelLarge) },
        )
    }
}

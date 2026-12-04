package com.musaw.muboxd.ui.library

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.EmptyState
import com.musaw.muboxd.ui.components.PosterCard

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${watchlist.size} in watchlist · ${watched.size} watched",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                SegmentedButton(
                    selected = status == WatchStatus.WATCHLIST,
                    onClick = { status = WatchStatus.WATCHLIST },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    colors = segmentedColors(),
                    label = { Text("Watchlist") },
                )
                SegmentedButton(
                    selected = status == WatchStatus.WATCHED,
                    onClick = { status = WatchStatus.WATCHED },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    colors = segmentedColors(),
                    label = { Text("Watched") },
                )
            }

            if (shown.isEmpty()) {
                EmptyState(
                    icon = if (type == MediaType.MOVIE) Icons.Filled.PlayArrow else Icons.AutoMirrored.Filled.List,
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
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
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
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Add") },
        )
    }
}

@Composable
private fun segmentedColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
    activeContentColor = MaterialTheme.colorScheme.primary,
    activeBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
    inactiveContainerColor = Color.Transparent,
    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    inactiveBorderColor = MaterialTheme.colorScheme.outline,
)

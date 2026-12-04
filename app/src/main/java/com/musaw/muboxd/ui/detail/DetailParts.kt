package com.musaw.muboxd.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.PosterImage
import com.musaw.muboxd.ui.components.SectionLabel
import com.musaw.muboxd.util.backdropUrl
import com.musaw.muboxd.util.formatRuntime

@Composable
fun DetailHeader(item: MediaItem, onBack: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(272.dp),
    ) {
        AsyncImage(
            model = backdropUrl(item.backdropPath ?: item.posterPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.45f),
                        0.55f to Color.Black.copy(alpha = 0.25f),
                        1f to MaterialTheme.colorScheme.background,
                    ),
                ),
        )
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(8.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            PosterImage(
                path = item.posterPath,
                title = item.title,
                modifier = Modifier
                    .width(98.dp)
                    .height(147.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column(
                Modifier
                    .weight(1f)
                    .align(Alignment.Bottom),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = metaLine(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (item.genres.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.genres.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun metaLine(item: MediaItem): String = listOfNotNull(
    item.year?.toString(),
    if (item.type == MediaType.MOVIE) formatRuntime(item.runtimeMinutes) else null,
    if (item.type == MediaType.MOVIE) "Movie" else "TV Series",
).joinToString(" · ")

@Composable
fun StatusSelector(
    status: WatchStatus,
    onChange: (WatchStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = status == WatchStatus.WATCHLIST,
            onClick = { onChange(WatchStatus.WATCHLIST) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                activeContentColor = MaterialTheme.colorScheme.primary,
                activeBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                inactiveContainerColor = Color.Transparent,
                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                inactiveBorderColor = MaterialTheme.colorScheme.outline,
            ),
            label = { Text("Watchlist") },
        )
        SegmentedButton(
            selected = status == WatchStatus.WATCHED,
            onClick = { onChange(WatchStatus.WATCHED) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                activeContentColor = MaterialTheme.colorScheme.primary,
                activeBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                inactiveContainerColor = Color.Transparent,
                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                inactiveBorderColor = MaterialTheme.colorScheme.outline,
            ),
            label = { Text("Watched") },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RatingPicker(
    rating: Int?,
    onRate: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Your rating")
            Spacer(Modifier.weight(1f))
            if (rating != null) {
                Text(
                    text = "Tap again to clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            (1..10).forEach { value ->
                FilterChip(
                    selected = rating == value,
                    onClick = { onRate(if (rating == value) null else value) },
                    label = { Text(value.toString()) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                )
            }
        }
    }
}

@Composable
fun OverviewSection(text: String, modifier: Modifier = Modifier) {
    if (text.isBlank()) return
    Column(modifier.fillMaxWidth()) {
        SectionLabel("Overview")
        Spacer(Modifier.height(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun RemoveButton(onRemove: () -> Unit, modifier: Modifier = Modifier) {
    var confirming by remember { mutableStateOf(false) }

    TextButton(
        onClick = { confirming = true },
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.height(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Remove from library")
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Remove from library?") },
            text = { Text("The rating and any episode progress for this title will be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onRemove()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text("Cancel") }
            },
        )
    }
}

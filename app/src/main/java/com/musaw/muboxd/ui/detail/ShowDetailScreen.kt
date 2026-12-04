package com.musaw.muboxd.ui.detail

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.EpisodeItem
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.SeasonGroup
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.InlineError
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.util.formatRuntime

@Composable
fun ShowDetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
) {
    val item by viewModel.item.collectAsStateWithLifecycle()
    val seasons by viewModel.seasons.collectAsStateWithLifecycle()

    val show = item
    if (show == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var expandedSeason by rememberSaveable { mutableStateOf<Int?>(null) }
    var autoExpanded by rememberSaveable { mutableStateOf(false) }

    // Open the season the viewer is actually up to, once, when episodes arrive.
    LaunchedEffect(seasons) {
        if (!autoExpanded && seasons.isNotEmpty()) {
            expandedSeason = seasons.firstOrNull { !it.allWatched }?.number ?: seasons.first().number
            autoExpanded = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item { DetailHeader(show, onBack) }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(12.dp))
                StatusSelector(status = show.status, onChange = viewModel::setStatus)
                Spacer(Modifier.height(16.dp))
                EpisodeProgress(show)
            }
        }

        if (show.status == WatchStatus.WATCHED) {
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    RatingPicker(rating = show.rating, onRate = viewModel::setRating)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Seasons",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (viewModel.syncing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(12.dp)
                            .size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    IconButton(onClick = viewModel::retry) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh episodes from TMDB",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        val error = viewModel.error
        if (error != null) {
            item {
                InlineError(
                    message = error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        if (seasons.isEmpty() && !viewModel.syncing && error == null) {
            item {
                Text(
                    text = "No episodes stored yet. Tap refresh to pull them from TMDB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }

        seasons.forEach { season ->
            item(key = "season-${season.number}") {
                SeasonCard(
                    group = season,
                    expanded = expandedSeason == season.number,
                    onToggleExpanded = {
                        expandedSeason = if (expandedSeason == season.number) null else season.number
                    },
                    onMarkSeason = { watched -> viewModel.setSeason(season.number, watched) },
                    onToggleEpisode = { episode ->
                        viewModel.toggleEpisode(
                            season = season.number,
                            episode = episode.episodeNumber,
                            watched = !episode.watched,
                        )
                    },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                OverviewSection(show.overview)
                Spacer(Modifier.height(28.dp))
                RemoveButton(onRemove = { viewModel.remove(onBack) })
            }
        }
    }
}

@Composable
private fun EpisodeProgress(show: MediaItem) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Episodes watched",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${show.watchedEpisodes} / ${show.totalEpisodes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { show.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Amber,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun SeasonCard(
    group: SeasonGroup,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onMarkSeason: (Boolean) -> Unit,
    onToggleEpisode: (EpisodeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded)
                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Season ${group.number}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${group.watchedCount} of ${group.total} watched",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onMarkSeason(!group.allWatched) }) {
                    Icon(
                        imageVector = if (group.allWatched) Icons.Filled.CheckCircle else Icons.Filled.Check,
                        contentDescription = if (group.allWatched) {
                            "Mark this season unwatched"
                        } else {
                            "Mark this season watched"
                        },
                        tint = if (group.allWatched) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.KeyboardArrowUp
                    } else {
                        Icons.Filled.KeyboardArrowDown
                    },
                    contentDescription = if (expanded) "Collapse season" else "Expand season",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (expanded) {
                group.episodes.forEach { episode ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    EpisodeRow(episode = episode, onToggle = { onToggleEpisode(episode) })
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeItem, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(start = 6.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = episode.watched,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Amber,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedColor = MaterialTheme.colorScheme.outline,
            ),
        )
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 10.dp),
        ) {
            Text(
                text = "${episode.episodeNumber}. ${episode.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (episode.watched) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = listOfNotNull(
                formatRuntime(episode.runtimeMinutes),
                episode.airDate,
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

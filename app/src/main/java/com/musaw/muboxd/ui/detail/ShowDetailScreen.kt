package com.musaw.muboxd.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.EpisodeItem
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.SeasonGroup
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.CircleIconButton
import com.musaw.muboxd.ui.components.InlineError
import com.musaw.muboxd.ui.components.SectionTitle
import com.musaw.muboxd.ui.components.TonalIconButton
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.ui.theme.Hairline
import com.musaw.muboxd.ui.theme.HairlineSoft
import com.musaw.muboxd.ui.theme.Ink
import com.musaw.muboxd.ui.theme.SurfaceHigh
import com.musaw.muboxd.ui.theme.SurfaceRaised
import com.musaw.muboxd.ui.theme.TextFaint
import com.musaw.muboxd.ui.theme.TextMuted
import com.musaw.muboxd.ui.theme.TextPrimary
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
            CircularProgressIndicator(color = Amber, strokeWidth = 2.5.dp)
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
                Spacer(Modifier.height(14.dp))
                StatusSelector(status = show.status, onChange = viewModel::setStatus)
                Spacer(Modifier.height(18.dp))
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
                    .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionTitle(
                    text = "Seasons",
                    modifier = Modifier.weight(1f),
                )
                if (viewModel.syncing) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.2.dp,
                            color = Amber,
                        )
                    }
                } else {
                    CircleIconButton(
                        icon = Icons.Filled.Refresh,
                        contentDescription = "Refresh episodes from TMDB",
                        onClick = viewModel::retry,
                        tint = TextMuted,
                        containerColor = SurfaceRaised,
                        borderColor = Hairline,
                    )
                }
            }
        }

        val error = viewModel.error
        if (error != null) {
            item {
                InlineError(
                    message = error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        }

        if (seasons.isEmpty() && !viewModel.syncing && error == null) {
            item {
                Text(
                    text = "No episodes stored yet. Tap refresh to pull them from TMDB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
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
                Spacer(Modifier.height(24.dp))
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
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${show.watchedEpisodes} / ${show.totalEpisodes}",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = Amber,
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { show.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Amber,
            trackColor = SurfaceHigh,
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
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "seasonChevron",
    )
    val seasonProgress = if (group.total > 0) group.watchedCount.toFloat() / group.total else 0f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = expanded,
                        role = Role.Button,
                        onValueChange = { onToggleExpanded() },
                    )
                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Season ${group.number}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${group.watchedCount} of ${group.total} watched",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(SurfaceHigh),
                    ) {
                        if (seasonProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(seasonProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(1.5.dp))
                                    .background(Amber),
                            )
                        }
                    }
                }
                TonalIconButton(
                    icon = if (group.allWatched) Icons.Filled.CheckCircle else Icons.Filled.Check,
                    contentDescription = if (group.allWatched) {
                        "Mark this season unwatched"
                    } else {
                        "Mark this season watched"
                    },
                    onClick = { onMarkSeason(!group.allWatched) },
                    tint = if (group.allWatched) Amber else TextMuted,
                    containerColor = SurfaceHigh,
                    borderColor = Hairline,
                    shape = CircleShape,
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse season" else "Expand season",
                    tint = TextMuted,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(24.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(durationMillis = 200)) +
                    fadeIn(animationSpec = tween(durationMillis = 150)),
                exit = shrinkVertically(animationSpec = tween(durationMillis = 180)) +
                    fadeOut(animationSpec = tween(durationMillis = 120)),
            ) {
                Column {
                    group.episodes.forEach { episode ->
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = HairlineSoft,
                        )
                        EpisodeRow(episode = episode, onToggle = { onToggleEpisode(episode) })
                    }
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
            .toggleable(
                value = episode.watched,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .padding(start = 14.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (episode.watched) Amber else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (episode.watched) Amber else Hairline,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (episode.watched) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = episode.episodeNumber.toString().padStart(2, '0'),
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            color = if (episode.watched) TextFaint else TextMuted,
            modifier = Modifier.widthIn(min = 26.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 2.dp),
        ) {
            Text(
                text = episode.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (episode.watched) FontWeight.Normal else FontWeight.Medium,
                color = if (episode.watched) TextMuted else TextPrimary,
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
                    color = if (episode.watched) TextFaint else TextMuted,
                )
            }
        }
    }
}

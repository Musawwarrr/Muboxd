package com.musaw.muboxd.ui.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.Note
import com.musaw.muboxd.model.ReportStats
import com.musaw.muboxd.ui.components.SectionLabel
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.util.formatMinutes
import com.musaw.muboxd.util.formatRating
import com.musaw.muboxd.util.plural

@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    onOpen: (MediaItem) -> Unit,
    onSearchNote: (String, Int?) -> Unit,
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    var titleFocused by remember { mutableStateOf(false) }
    var ratingFocused by remember { mutableStateOf(false) }
    val editing = titleFocused || ratingFocused

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Report", style = MaterialTheme.typography.titleLarge)

        // Collapsed while the note input is focused: the keyboard would otherwise squeeze the
        // notes card down to a sliver. The report is one tap away again when focus leaves.
        AnimatedVisibility(
            visible = !editing,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Movies",
                        headline = formatMinutes(stats.movieMinutes),
                        detail = "${stats.movieCount} watched · avg ${formatRating(stats.movieAvgRating)}",
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "TV",
                        headline = formatMinutes(stats.tvMinutes),
                        detail = "${plural(stats.showCount, "show")} · ${plural(stats.episodeCount, "ep", "eps")} · avg ${formatRating(stats.tvAvgRating)}",
                        modifier = Modifier.weight(1f),
                    )
                }

                RatingHistogram(stats)
            }
        }

        OfflineNotesCard(
            notes = notes,
            draftTitle = viewModel.draftTitle,
            draftRating = viewModel.draftRating,
            onTitleChange = viewModel::onTitleChange,
            onRatingChange = viewModel::onRatingChange,
            onAdd = viewModel::addNote,
            onDelete = viewModel::deleteNote,
            onOpenNote = onSearchNote,
            onTitleFocus = { titleFocused = it },
            onRatingFocus = { ratingFocused = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    headline: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            SectionLabel(label)
            Spacer(Modifier.height(6.dp))
            Text(headline, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RatingHistogram(stats: ReportStats) {
    val total = stats.histogram.sumOf { it.count }
    val peak = stats.histogram.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(16.dp)) {
            SectionLabel("Rating spread")
            Spacer(Modifier.height(10.dp))
            if (total == 0) {
                Text(
                    text = "Rate something you have watched and it will show up here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                stats.histogram.sortedByDescending { it.rating }.forEach { bucket ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = bucket.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(20.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        ) {
                            if (bucket.count > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(bucket.count.toFloat() / peak)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Amber),
                                )
                            }
                        }
                        Text(
                            text = bucket.count.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(26.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineNotesCard(
    notes: List<Note>,
    draftTitle: String,
    draftRating: String,
    onTitleChange: (String) -> Unit,
    onRatingChange: (String) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
    onOpenNote: (String, Int?) -> Unit,
    onTitleFocus: (Boolean) -> Unit,
    onRatingFocus: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Offline Ratings")
                Spacer(Modifier.weight(1f))
                if (notes.isNotEmpty()) {
                    Text(
                        text = plural(notes.size, "note"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextField(
                    value = draftTitle,
                    onValueChange = onTitleChange,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { onTitleFocus(it.isFocused) },
                    placeholder = { Text("Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAdd() }),
                    colors = noteFieldColors(),
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = draftRating,
                        onValueChange = onRatingChange,
                        modifier = Modifier
                            .width(56.dp)
                            .onFocusChanged { onRatingFocus(it.isFocused) },
                        placeholder = { Text("–") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onAdd() }),
                        colors = noteFieldColors(),
                    )
                }

                FilledIconButton(
                    onClick = onAdd,
                    enabled = draftTitle.isNotBlank(),
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add note",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 2.dp),
            ) {
                items(notes, key = { it.id }) { note ->
                    NoteRow(
                        note = note,
                        onClick = { onOpenNote(note.title, note.rating) },
                        onDelete = { onDelete(note.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteRow(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (note.rating != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${note.rating}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Amber,
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove note",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun noteFieldColors(): TextFieldColors = TextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = MaterialTheme.colorScheme.primary,
)

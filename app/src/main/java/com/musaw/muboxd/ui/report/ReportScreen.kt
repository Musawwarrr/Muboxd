package com.musaw.muboxd.ui.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.IconButtonDefaults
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
import com.musaw.muboxd.ui.components.SectionTitle
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.ui.theme.Hairline
import com.musaw.muboxd.ui.theme.HairlineSoft
import com.musaw.muboxd.ui.theme.Ink
import com.musaw.muboxd.ui.theme.SurfaceHigh
import com.musaw.muboxd.ui.theme.SurfaceRaised
import com.musaw.muboxd.ui.theme.TextFaint
import com.musaw.muboxd.ui.theme.TextMuted
import com.musaw.muboxd.ui.theme.TextPrimary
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
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Report", style = MaterialTheme.typography.titleLarge)

        // Collapsed while the note input is focused: the keyboard would otherwise squeeze the
        // notes card down to a sliver. The report is one tap away again when focus leaves.
        AnimatedVisibility(
            visible = !editing,
            enter = expandVertically(animationSpec = tween(durationMillis = 200)) +
                fadeIn(animationSpec = tween(durationMillis = 150)),
            exit = shrinkVertically(animationSpec = tween(durationMillis = 180)) +
                fadeOut(animationSpec = tween(durationMillis = 100)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SummaryLedger(stats)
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

private val timePairRegex = Regex("(\\d[\\d.,k]*)\\s+(hrs|hours|mins|m)")

/** Keeps each number glued to its unit so a wrapped headline breaks as "10 hrs" / "40 mins". */
private fun ledgerTime(text: String): String =
    timePairRegex.replace(text) { "${it.groupValues[1]}\u00A0${it.groupValues[2]}" }

@Composable
private fun SummaryLedger(stats: ReportStats) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, HairlineSoft),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(Amber),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                StatColumn(
                    label = "Movies",
                    headline = ledgerTime(formatMinutes(stats.movieMinutes)),
                    //detail = "${stats.movieCount} watched · avg ${formatRating(stats.movieAvgRating)}",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 14.dp),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Hairline),
                )
                StatColumn(
                    label = "TV",
                    headline = ledgerTime(formatMinutes(stats.tvMinutes)),
                    //detail = "${plural(stats.showCount, "show")} · ${plural(stats.episodeCount, "ep", "eps")} · avg ${formatRating(stats.tvAvgRating)}",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    headline: String,
    //detail: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = TextMuted,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = headline,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            maxLines = 2,
        )
//        Spacer(Modifier.height(6.dp))
//        Text(
//            text = detail,
//            style = MaterialTheme.typography.labelMedium,
//            color = TextMuted,
//        )
    }
}

@Composable
private fun RatingHistogram(stats: ReportStats) {
    val total = stats.histogram.sumOf { it.count }
    val peak = stats.histogram.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, HairlineSoft),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            SectionTitle("Rating spread")
            Spacer(Modifier.height(12.dp))
            if (total == 0) {
                Text(
                    text = "Rate something you have watched and it will show up here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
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
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = TextMuted,
                            modifier = Modifier.width(22.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(SurfaceHigh),
                        ) {
                            if (bucket.count > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(bucket.count.toFloat() / peak)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Amber),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = bucket.count.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(24.dp),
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
    var titleFocused by remember { mutableStateOf(false) }
    var ratingFocused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(12.dp)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, HairlineSoft),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Offline notes")
                Spacer(Modifier.weight(1f))
                if (notes.isNotEmpty()) {
                    Text(
                        text = plural(notes.size, "note"),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(
                    value = draftTitle,
                    onValueChange = onTitleChange,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged {
                            titleFocused = it.isFocused
                            onTitleFocus(it.isFocused)
                        }
                        .border(
                            width = 1.dp,
                            color = if (titleFocused) Amber.copy(alpha = 0.65f) else Hairline,
                            shape = fieldShape,
                        ),
                    placeholder = {
                        Text(
                            text = "Title",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    singleLine = true,
                    shape = fieldShape,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAdd() }),
                    colors = noteFieldColors(),
                )

                TextField(
                    value = draftRating,
                    onValueChange = onRatingChange,
                    modifier = Modifier
                        .width(60.dp)
                        .onFocusChanged {
                            ratingFocused = it.isFocused
                            onRatingFocus(it.isFocused)
                        }
                        .border(
                            width = 1.dp,
                            color = if (ratingFocused) Amber.copy(alpha = 0.65f) else Hairline,
                            shape = fieldShape,
                        ),
                    placeholder = {
                        Text(
                            text = "–",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                    singleLine = true,
                    shape = fieldShape,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onAdd() }),
                    colors = noteFieldColors(),
                )

                FilledIconButton(
                    onClick = onAdd,
                    enabled = draftTitle.isNotBlank(),
                    modifier = Modifier.size(48.dp),
                    shape = fieldShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Amber,
                        contentColor = Ink,
                        disabledContainerColor = SurfaceHigh,
                        disabledContentColor = TextFaint,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add note",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 2.dp),
            ) {
                items(notes, key = { it.id }) { note ->
                    NoteRow(
                        note = note,
                        onClick = { onOpenNote(note.title, note.rating) },
                        onDelete = { onDelete(note.id) },
                        modifier = Modifier.animateItem(),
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
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceHigh)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (note.rating != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = note.rating.toString(),
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = Amber,
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove note",
                tint = TextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun noteFieldColors(): TextFieldColors = TextFieldDefaults.colors(
    focusedContainerColor = SurfaceHigh,
    unfocusedContainerColor = SurfaceHigh,
    disabledContainerColor = SurfaceHigh,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedPlaceholderColor = TextMuted,
    unfocusedPlaceholderColor = TextMuted,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    cursorColor = Amber,
)

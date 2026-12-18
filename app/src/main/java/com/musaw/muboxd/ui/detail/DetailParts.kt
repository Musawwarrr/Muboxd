package com.musaw.muboxd.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.musaw.muboxd.model.MediaItem
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.components.CircleIconButton
import com.musaw.muboxd.ui.components.PosterImage
import com.musaw.muboxd.ui.components.SectionTitle
import com.musaw.muboxd.ui.components.SegmentedSwitch
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.ui.theme.ArchivoNarrow
import com.musaw.muboxd.ui.theme.Danger
import com.musaw.muboxd.ui.theme.Ink
import com.musaw.muboxd.ui.theme.SurfaceHigh
import com.musaw.muboxd.ui.theme.SurfaceRaised
import com.musaw.muboxd.ui.theme.TextFaint
import com.musaw.muboxd.ui.theme.TextMuted
import com.musaw.muboxd.ui.theme.TextPrimary
import com.musaw.muboxd.util.backdropUrl
import com.musaw.muboxd.util.formatRuntime
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailHeader(item: MediaItem, onBack: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(320.dp),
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
                        0f to Color.Black.copy(alpha = 0.58f),
                        0.46f to Color.Black.copy(alpha = 0.24f),
                        0.82f to Color.Black.copy(alpha = 0.74f),
                        1f to MaterialTheme.colorScheme.background,
                    ),
                ),
        )
        CircleIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            PosterImage(
                path = item.posterPath,
                title = item.title,
                modifier = Modifier
                    .width(100.dp)
                    .height(150.dp)
                    .shadow(12.dp, RoundedCornerShape(10.dp), ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(16.dp))
            Column(
                Modifier
                    .weight(1f)
                    .align(Alignment.Bottom),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = metaLine(item),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )
                if (item.genres.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        item.genres.forEach { genre ->
                            val shape = RoundedCornerShape(5.dp)
                            Text(
                                text = genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary.copy(alpha = 0.86f),
                                modifier = Modifier
                                    .clip(shape)
                                    .background(Color.Black.copy(alpha = 0.42f))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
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
    SegmentedSwitch(
        options = listOf("Watchlist", "Watched"),
        selectedIndex = if (status == WatchStatus.WATCHLIST) 0 else 1,
        onSelect = { index ->
            onChange(if (index == 0) WatchStatus.WATCHLIST else WatchStatus.WATCHED)
        },
        modifier = modifier,
    )
}

@Composable
fun RatingPicker(
    rating: Int?,
    onRate: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Your rating")
            Spacer(Modifier.weight(1f))
            Text(
                text = if (rating != null) "$rating / 10" else "— / 10",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = ArchivoNarrow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = if (rating != null) Amber else TextMuted,
            )
            AnimatedVisibility(visible = rating != null) {
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .widthIn(min = 48.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Clear rating",
                            onClick = { onRate(null) },
                        )
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        DiscreteRatingSlider(rating = rating, onRate = onRate)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscreteRatingSlider(
    rating: Int?,
    onRate: (Int?) -> Unit,
) {
    val rated = rating != null
    val fraction = if (rated) (rating!! - 1) / 9f else 0f
    Slider(
        value = (rating ?: 1).toFloat(),
        onValueChange = { value ->
            val next = value.roundToInt().coerceIn(1, 10)
            if (next != rating) onRate(next)
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Your rating"
                stateDescription = if (rated) "$rating out of 10" else "Not rated"
            },
        valueRange = 1f..10f,
        steps = 8,
        thumb = {
            if (rated) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Amber),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Ink),
                    )
                }
            } else {
                Spacer(Modifier.size(24.dp))
            }
        },
        track = {
            val trackColor = SurfaceHigh
            val inactiveDot = TextFaint
            val activeDot = Ink.copy(alpha = 0.55f)
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                val centerY = size.height / 2f
                val stroke = 4.dp.toPx()
                drawLine(
                    color = trackColor,
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                if (rated && fraction > 0f) {
                    drawLine(
                        color = Amber,
                        start = Offset(0f, centerY),
                        end = Offset(size.width * fraction, centerY),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
                val dotRadius = 1.75.dp.toPx()
                for (index in 0..9) {
                    val x = size.width * index / 9f
                    val active = rated && index <= (fraction * 9f + 0.001f)
                    drawCircle(
                        color = if (active) activeDot else inactiveDot.copy(alpha = 0.8f),
                        radius = dotRadius,
                        center = Offset(x, centerY),
                    )
                }
            }
        },
    )
}

@Composable
fun OverviewSection(text: String, modifier: Modifier = Modifier) {
    if (text.isBlank()) return
    Column(modifier.fillMaxWidth()) {
        SectionTitle("Overview")
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
        )
    }
}

@Composable
fun RemoveButton(onRemove: () -> Unit, modifier: Modifier = Modifier) {
    var confirming by remember { mutableStateOf(false) }

    TextButton(
        onClick = { confirming = true },
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = Danger),
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text("Remove from library", style = MaterialTheme.typography.labelLarge)
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = SurfaceRaised,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = {
                Text(
                    text = "Remove from library?",
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(
                    text = "The rating and any episode progress for this title will be deleted.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onRemove()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Danger),
                ) {
                    Text("Remove", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirming = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextMuted),
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

package com.musaw.muboxd.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musaw.muboxd.model.WatchStatus
import com.musaw.muboxd.ui.theme.Amber

@Composable
fun MovieDetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
) {
    val item by viewModel.item.collectAsStateWithLifecycle()
    val movie = item
    if (movie == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Amber, strokeWidth = 2.5.dp)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item { DetailHeader(movie, onBack) }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(14.dp))
                StatusSelector(status = movie.status, onChange = viewModel::setStatus)
            }
        }

        if (movie.status == WatchStatus.WATCHED) {
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    RatingPicker(rating = movie.rating, onRate = viewModel::setRating)
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                OverviewSection(movie.overview)
                Spacer(Modifier.height(28.dp))
                RemoveButton(onRemove = { viewModel.remove(onBack) })
            }
        }
    }
}

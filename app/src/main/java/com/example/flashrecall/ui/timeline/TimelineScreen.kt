package com.example.flashrecall.ui.timeline

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TimelineScreen(
        onPhotoClick: (Long) -> Unit, // Navigate to detail
        viewModel: TimelineViewModel =
                viewModel(
                        factory =
                                TimelineViewModelFactory(
                                        PhotoRepository(
                                                FlashRecallDatabase.getDatabase(
                                                                LocalContext.current
                                                        )
                                                        .photoDao(),
                                                LocalContext.current
                                        )
                                )
                )
) {
        val groupedPhotos by viewModel.groupedPhotos.collectAsState()

        // Sort dates descending
        val sortedDates = groupedPhotos.keys.sortedDescending()

        LazyColumn(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(bottom = 80.dp) // Space for Nav
        ) {
                sortedDates.forEach { date ->
                        stickyHeader { Header(date = date) }

                        item {
                                val photos = groupedPhotos[date] ?: emptyList()
                                PhotoGrid(photos = photos, onPhotoClick = onPhotoClick)
                        }
                }
        }
}

@Composable
fun Header(date: String) {
        Box(
                modifier =
                        Modifier.fillMaxWidth()
                                .background(
                                        MaterialTheme.colorScheme.background
                                ) // Sticky header matches background
                                .padding(vertical = 16.dp, horizontal = 24.dp)
        ) {
                Text(
                        text = date,
                        style =
                                MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                )
                )
        }
}

@Composable
fun PhotoGrid(photos: List<Photo>, onPhotoClick: (Long) -> Unit) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                photos.chunked(3).forEach { rowPhotos ->
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                                rowPhotos.forEach { photo ->
                                        Box(
                                                modifier =
                                                        Modifier.weight(1f)
                                                                .aspectRatio(1f)
                                                                .clip(RoundedCornerShape(16.dp))
                                                                .clickable {
                                                                        onPhotoClick(photo.id)
                                                                }
                                        ) {
                                                AsyncImage(
                                                        model =
                                                                ImageRequest.Builder(
                                                                                LocalContext.current
                                                                        )
                                                                        .data(photo.uri)
                                                                        .crossfade(true)
                                                                        .build(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                )
                                        }
                                }
                                // Fill empty space if row incomplete
                                repeat(3 - rowPhotos.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                }
                        }
                }
        }
}

package com.example.flashrecall.ui.timeline

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import kotlinx.coroutines.launch

class DayDetailViewModel(private val repository: PhotoRepository) : ViewModel() {
    var photo by mutableStateOf<Photo?>(null)
        private set

    fun loadPhoto(id: Long) {
        viewModelScope.launch { photo = repository.getPhotoById(id) }
    }

    fun saveComment(comment: String) {
        viewModelScope.launch {
            photo?.let {
                val updated = it.copy(comment = comment)
                repository.updatePhoto(updated)
                photo = updated
            }
        }
    }

    fun toggleTag(tag: String) {
        viewModelScope.launch {
            photo?.let { current ->
                val newTags =
                        if (current.tags.contains(tag)) {
                            current.tags - tag
                        } else {
                            current.tags + tag
                        }
                val updated = current.copy(tags = newTags)
                repository.updatePhoto(updated)
                photo = updated
            }
        }
    }
}

class DayDetailViewModelFactory(private val repository: PhotoRepository) :
        ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DayDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return DayDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
        photoId: Long,
        onBack: () -> Unit,
        viewModel: DayDetailViewModel =
                viewModel(
                        factory =
                                DayDetailViewModelFactory(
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
    LaunchedEffect(photoId) { viewModel.loadPhoto(photoId) }

    val photo = viewModel.photo

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Button(onClick = onBack) { Text("Back") }

        if (photo != null) {
            AsyncImage(
                    model =
                            ImageRequest.Builder(LocalContext.current)
                                    .data(photo.uri)
                                    .crossfade(true)
                                    .build(),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            )

            var commentText by remember(photo.comment) { mutableStateOf(photo.comment ?: "") }

            OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Comment") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
            )

            Text(
                    "Tags",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
            )

            val availableTags =
                    listOf(
                            "Life",
                            "Career",
                            "Inspiration",
                            "Literature"
                    ) // Should ideally come from shared VM or Repository

            FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement =
                            androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                availableTags.forEach { tag ->
                    androidx.compose.material3.FilterChip(
                            selected = photo.tags.contains(tag),
                            onClick = { viewModel.toggleTag(tag) },
                            label = { Text(tag) }
                    )
                }
            }

            Button(
                    onClick = { viewModel.saveComment(commentText) },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) { Text("Save Comment") }
        } else {
            Text("Loading...")
        }
    }
}

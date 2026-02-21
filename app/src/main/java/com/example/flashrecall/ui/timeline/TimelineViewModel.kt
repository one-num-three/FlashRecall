package com.example.flashrecall.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimelineViewModel(private val repository: PhotoRepository) : ViewModel() {

    // Group photos by date string (e.g., "yyyy-MM-dd")
    val groupedPhotos: StateFlow<Map<String, List<Photo>>> = repository.allPhotos
        .map { photos ->
            photos.groupBy { photo ->
                formatDate(photo.dateTaken)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    suspend fun updateComment(photoId: Long, comment: String) {
        val photo = repository.getPhotoById(photoId)
        photo?.let {
            repository.updatePhoto(it.copy(comment = comment))
        }
    }
}

class TimelineViewModelFactory(private val repository: PhotoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimelineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimelineViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

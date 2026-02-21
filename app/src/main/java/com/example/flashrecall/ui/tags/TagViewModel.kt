package com.example.flashrecall.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class TagViewModel(private val repository: PhotoRepository) : ViewModel() {

    val availableTags = listOf("Life", "Career", "Inspiration", "Literature")
    
    // Currently selected tag filter
    private val _selectedTag = MutableStateFlow<String?>(null)
    val selectedTag: StateFlow<String?> = _selectedTag

    // Photos filtered by tag
    val photos: StateFlow<List<Photo>> = combine(
        repository.allPhotos,
        _selectedTag
    ) { photos, tag ->
        if (tag == null) {
            photos // Show all or none? "Filter view photos" implies show filtered. 
            // If no tag selected, maybe show all or empty? Let's show all for now, or grouped by tag?
            // User says "Knowledge Tree... Tag Screen... Filter photos".
            emptyList()
        } else {
            photos.filter { it.tags.contains(tag) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTag(tag: String) {
        if (_selectedTag.value == tag) {
            _selectedTag.value = null // Toggle off
        } else {
            _selectedTag.value = tag
        }
    }
}

class TagViewModelFactory(private val repository: PhotoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TagViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TagViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

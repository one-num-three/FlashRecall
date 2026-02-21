package com.example.flashrecall.ui.cleanup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flashrecall.data.Comment
import com.example.flashrecall.data.CommentDao
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import java.util.Stack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CleanupViewModel(
        private val repository: PhotoRepository,
        private val commentDao: CommentDao
) : ViewModel() {

    // Photos that user has "Kept" (swiped left) in this session, to hide them temporarily.
    private val _skippedIds = MutableStateFlow<Set<Long>>(emptySet())

    // Combined flow: All active photos minus skipped ones
    val photos: StateFlow<List<Photo>> =
            combine(repository.allPhotos, _skippedIds) { all, skipped ->
                        all.filter { !skipped.contains(it.id) }
                    }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States for Dialogs
    private val _uiState = MutableStateFlow(CleanupUiState())
    val uiState: StateFlow<CleanupUiState> = _uiState

    // History for Undo
    private val _history = Stack<PhotoAction>()
    val canUndo: Boolean
        get() = _history.isNotEmpty()
    private val _canUndoState = MutableStateFlow(false)
    val isUndoAvailable: StateFlow<Boolean> = _canUndoState

    // Permission Recovery (Android 10+) - Not needed for soft delete, but kept if we need it later
    // or for other ops
    private val _recoverableAction = MutableStateFlow<android.content.IntentSender?>(null)
    val recoverableAction: StateFlow<android.content.IntentSender?> = _recoverableAction

    // Trash Monitoring
    val trashCount: StateFlow<Long> =
            repository.trashCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // Check threshold on launch or when count changes
    init {
        viewModelScope.launch {
            trashCount.collect { count ->
                if (count >= 100 && !_uiState.value.hasShownTrashFullWarning) {
                    _uiState.update {
                        it.copy(showTrashFullDialog = true, hasShownTrashFullWarning = true)
                    }
                }
            }
        }
    }

    fun onSwipeLeft(photo: Photo) {
        // Keep -> Add to skipped
        _skippedIds.update { it + photo.id }
        addToHistory(PhotoAction.Keep(photo.id))
    }

    // 切换收藏状态
    fun toggleFavorite(photo: Photo) {
        viewModelScope.launch { repository.toggleFavorite(photo.id, !photo.isFavorite) }
    }

    fun onSwipeRight(photo: Photo) {
        // Move to Trash (Soft Delete) - No confirmation needed
        viewModelScope.launch {
            repository.moveToTrash(photo)
            addToHistory(PhotoAction.Delete(photo))
            // UI update handled by flow
        }
    }

    /*
    fun confirmDelete() {
        // ... Removed permanent delete logic ...
    }
    */

    fun onRecoverableActionHandled() {
        _recoverableAction.value = null
    }

    fun dismissTrashFullDialog() {
        _uiState.update { it.copy(showTrashFullDialog = false) }
    }

    fun onUndo() {
        if (_history.isNotEmpty()) {
            val lastAction = _history.pop()
            _canUndoState.value = _history.isNotEmpty()

            when (lastAction) {
                is PhotoAction.Delete -> {
                    // Undo Soft Delete -> Restore
                    viewModelScope.launch { repository.restoreFromTrash(lastAction.photo) }
                }
                is PhotoAction.Keep -> {
                    // It was skipped. Unskip it.
                    _skippedIds.update { it - lastAction.photoId }
                }
            }
        }
    }

    private fun addToHistory(action: PhotoAction) {
        _history.push(action)
        _canUndoState.value = true
    }

    // Tag Management
    fun onLongPress(photo: Photo) {
        _uiState.update { it.copy(showTagDialog = true, photoForTags = photo) }
    }

    fun dismissTagDialog() {
        _uiState.update { it.copy(showTagDialog = false, photoForTags = null) }
    }

    fun toggleTag(tag: String) {
        val photo = _uiState.value.photoForTags ?: return
        val currentTags = photo.tags.toMutableList()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        updatePhotoTags(photo, currentTags)
    }

    fun addNewTag(newTag: String) {
        val photo = _uiState.value.photoForTags ?: return
        if (newTag.isBlank()) return

        val tag = newTag.trim()
        val currentTags = photo.tags.toMutableList()
        if (!currentTags.contains(tag)) {
            currentTags.add(tag)
            updatePhotoTags(photo, currentTags)
        }
    }

    private fun updatePhotoTags(photo: Photo, newTags: List<String>) {
        viewModelScope.launch {
            repository.updateTags(photo.id, newTags)
            _uiState.update { it.copy(photoForTags = photo.copy(tags = newTags)) }
        }
    }

    fun getAvailableTags(): List<String> {
        val defaultTags = listOf("Life", "Career", "Inspiration", "Literature")
        val current = _uiState.value.photoForTags?.tags ?: emptyList()
        return (defaultTags + current).distinct().sorted()
    }

    // Comment Editing
    fun onCommentClick(photo: Photo) {
        _uiState.update { it.copy(showCommentDialog = true, photoForComment = photo) }
    }

    fun dismissCommentDialog() {
        _uiState.update { it.copy(showCommentDialog = false, photoForComment = null) }
    }

    fun getCommentsForPhoto(photoId: Long) = commentDao.getCommentsForPhoto(photoId)

    fun addComment(text: String) {
        val photo = _uiState.value.photoForComment ?: return
        if (text.isBlank()) return
        viewModelScope.launch { commentDao.insert(Comment(photoId = photo.id, text = text.trim())) }
    }

    fun deleteComment(comment: Comment) {
        viewModelScope.launch { commentDao.delete(comment) }
    }

    sealed class PhotoAction {
        data class Delete(val photo: Photo) : PhotoAction()
        data class Keep(val photoId: Long) : PhotoAction()
    }
}

class CleanupViewModelFactory(
        private val repository: PhotoRepository,
        private val commentDao: CommentDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CleanupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return CleanupViewModel(repository, commentDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class CleanupUiState(
        val showDeleteDialog: Boolean =
                false, // Deprecated, kept if needed for transition or remove
        val photoToDelete: Photo? = null,
        val showTagDialog: Boolean = false,
        val photoForTags: Photo? = null,
        val showTrashFullDialog: Boolean = false,
        val hasShownTrashFullWarning: Boolean = false,
        val showCommentDialog: Boolean = false,
        val photoForComment: Photo? = null
)

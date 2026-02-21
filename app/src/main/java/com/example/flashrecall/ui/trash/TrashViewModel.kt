package com.example.flashrecall.ui.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrashViewModel(private val repository: PhotoRepository) : ViewModel() {

    // Trashed photos from DB
    val trashedPhotos: StateFlow<List<Photo>> =
            repository.trashedPhotos.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    emptyList()
            )

    private val _uiState = MutableStateFlow(TrashUiState())
    val uiState: StateFlow<TrashUiState> = _uiState

    // Permission Recovery (Android 10+) or Batch Delete (Android 11+)
    private val _recoverableAction = MutableStateFlow<android.content.IntentSender?>(null)
    val recoverableAction: StateFlow<android.content.IntentSender?> = _recoverableAction

    fun onRestore(photo: Photo) {
        viewModelScope.launch { repository.restoreFromTrash(photo) }
    }

    fun onEmptyTrashClick() {
        _uiState.update { it.copy(showEmptyConfirmDialog = true) }
    }

    fun cancelEmptyTrash() {
        _uiState.update { it.copy(showEmptyConfirmDialog = false) }
    }

    fun confirmEmptyTrash() {
        _uiState.update { it.copy(showEmptyConfirmDialog = false, isDeleting = true) }
        viewModelScope.launch {
            val photos = trashedPhotos.value
            if (photos.isEmpty()) {
                _uiState.update { it.copy(isDeleting = false) }
                return@launch
            }

            // For Android 11+, try batch delete request first to get one big dialog
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val pendingIntent = repository.createBatchDeleteIntent(photos)
                if (pendingIntent != null) {
                    _recoverableAction.value = pendingIntent.intentSender
                    _uiState.update { it.copy(isDeleting = false) }
                    return@launch
                }
            }

            // If not Android 11+ or no PendingIntent, fall back to sequential delete
            executeEmptyTrash(photos)
        }
    }

    private suspend fun executeEmptyTrash(photos: List<Photo>) {
        try {
            val failed = repository.deleteTrashedPhotos(photos)
            _uiState.update {
                it.copy(
                        isDeleting = false,
                        deleteResult =
                                if (failed.isEmpty()) "Trash Emptied"
                                else "Failed to delete ${failed.size} items"
                )
            }
        } catch (e: android.app.RecoverableSecurityException) {
            _recoverableAction.value = e.userAction.actionIntent.intentSender
            _uiState.update { it.copy(isDeleting = false) }
        } catch (e: Exception) {
            e.printStackTrace()
            _uiState.update {
                it.copy(isDeleting = false, deleteResult = "An error occurred during deletion")
            }
        }
    }

    fun onRecoverableActionHandled() {
        _recoverableAction.value = null
        // After permission is granted (either via Batch intent or single
        // RecoverableSecurityException),
        // we run executeEmptyTrash to sync the database with the now-deleted (or
        // ready-to-be-deleted) files.
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            executeEmptyTrash(trashedPhotos.value)
        }
    }

    fun dismissResult() {
        _uiState.update { it.copy(deleteResult = null) }
    }
}

class TrashViewModelFactory(private val repository: PhotoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrashViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return TrashViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class TrashUiState(
        val showEmptyConfirmDialog: Boolean = false,
        val isDeleting: Boolean = false,
        val deleteResult: String? = null
)

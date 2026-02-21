package com.example.flashrecall.ui.trash

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
        onBack: () -> Unit,
        viewModel: TrashViewModel =
                viewModel(
                        factory =
                                TrashViewModelFactory(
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
    val photos by viewModel.trashedPhotos.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val recoverableAction by viewModel.recoverableAction.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Permission Launcher
    val permissionLauncher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                if (result.resultCode == android.app.Activity.RESULT_OK) {
                    viewModel.onRecoverableActionHandled()
                }
            }

    // Effect to trigger launcher
    LaunchedEffect(recoverableAction) {
        recoverableAction?.let { intentSender ->
            permissionLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
        }
    }

    LaunchedEffect(uiState.deleteResult) {
        uiState.deleteResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissResult()
        }
    }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text("Trash Bin (${photos.size})") },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            if (photos.isNotEmpty()) {
                                TextButton(onClick = { viewModel.onEmptyTrashClick() }) {
                                    Text("Empty Trash", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (photos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Trash is empty", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 100.dp),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(photos, key = { it.id }) { photo ->
                        TrashItem(photo = photo, onRestore = { viewModel.onRestore(photo) })
                    }
                }
            }

            if (uiState.isDeleting) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (uiState.showEmptyConfirmDialog) {
        AlertDialog(
                onDismissRequest = { viewModel.cancelEmptyTrash() },
                title = { Text("Empty Trash?") },
                text = {
                    Text(
                            "All items will be permanently deleted from your device. This cannot be undone."
                    )
                },
                confirmButton = {
                    Button(
                            onClick = { viewModel.confirmEmptyTrash() },
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                    )
                    ) { Text("Empty Trash") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelEmptyTrash() }) { Text("Cancel") }
                }
        )
    }
}

@Composable
fun TrashItem(photo: Photo, onRestore: () -> Unit) {
    Card {
        Box {
            AsyncImage(
                    model =
                            ImageRequest.Builder(LocalContext.current)
                                    .data(photo.uri)
                                    .crossfade(true)
                                    .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.aspectRatio(1f)
            )

            // Restore Button Overlay
            IconButton(onClick = onRestore, modifier = Modifier.align(Alignment.BottomEnd)) {
                androidx.compose.material3.Surface(
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                ) {
                    Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Restore",
                            modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}

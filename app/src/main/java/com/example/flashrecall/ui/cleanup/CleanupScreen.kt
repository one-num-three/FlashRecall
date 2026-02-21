package com.example.flashrecall.ui.cleanup

import android.app.Activity
import android.content.IntentSender
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.Photo
import com.example.flashrecall.data.PhotoRepository
import com.example.flashrecall.ui.components.ActionBar
import com.example.flashrecall.ui.components.FlashCard
import com.example.flashrecall.ui.theme.TagRed
import com.example.flashrecall.ui.theme.TagRedText
import kotlin.math.abs
import kotlinx.coroutines.launch

@Composable
fun CleanupScreen(
        onTrashClick: () -> Unit,
        viewModel: CleanupViewModel = rememberCleanupViewModel()
) {
    val photos by viewModel.photos.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val recoverableAction by viewModel.recoverableAction.collectAsState()

    // index / handedness
    var currentIndex by rememberSaveable { mutableStateOf(0) }
    var isRightHandMode by rememberSaveable { mutableStateOf(false) } // default LH

    // keep index safe when list changes
    LaunchedEffect(photos.size) {
        if (photos.isEmpty()) {
            currentIndex = 0
        } else if (currentIndex > photos.lastIndex) {
            currentIndex = photos.lastIndex
        }
    }

    // permission flow
    RecoverablePermissionEffect(
            recoverableAction = recoverableAction,
            onHandled = viewModel::onRecoverableActionHandled
    )

    val currentPhoto = photos.getOrNull(currentIndex)

    Column(
            modifier =
                    Modifier.fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CleanupTopBar(
                isRightHandMode = isRightHandMode,
                onToggleHandMode = { isRightHandMode = !isRightHandMode },
                onTrashClick = onTrashClick
        )

        if (photos.isEmpty() || currentPhoto == null) {
            Spacer(modifier = Modifier.weight(1f))
            CleanupEmptyState(onShuffleAgain = { /* TODO: refresh/shuffle if you want */})
            Spacer(modifier = Modifier.weight(1f))
        } else {
            PhotoSwipeDeck(
                    photos = photos,
                    currentIndex = currentIndex,
                    onIndexChange = { currentIndex = it },
                    isRightHandMode = isRightHandMode,
                    onKeep = viewModel::onSwipeLeft,
                    onDelete = viewModel::onSwipeRight,
                    onFavorite = viewModel::toggleFavorite,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp)
            )
        }
    }

    // Trash full dialog
    if (uiState.showTrashFullDialog) {
        TrashFullDialog(
                onGoToTrash = {
                    viewModel.dismissTrashFullDialog()
                    onTrashClick()
                },
                onLater = viewModel::dismissTrashFullDialog
        )
    }

    // Tag management dialog
    if (uiState.showTagDialog && uiState.photoForTags != null) {
        TagManagementDialog(
                currentTags = uiState.photoForTags!!.tags,
                availableTags = viewModel.getAvailableTags(),
                onDismiss = viewModel::dismissTagDialog,
                onToggleTag = viewModel::toggleTag,
                onAddTag = viewModel::addNewTag
        )
    }
}

/* -------------------------------------------
 * ViewModel provider (remember DB + factory)
 * ------------------------------------------- */
@Composable
private fun rememberCleanupViewModel(): CleanupViewModel {
    val context = LocalContext.current
    val db = remember(context) { FlashRecallDatabase.getDatabase(context) }
    val factory =
            remember(context, db) {
                CleanupViewModelFactory(PhotoRepository(db.photoDao(), context), db.commentDao())
            }
    return viewModel(factory = factory)
}

/* -------------------------------------------
 * Permission handler (recoverable delete etc.)
 * ------------------------------------------- */
@Composable
private fun RecoverablePermissionEffect(recoverableAction: IntentSender?, onHandled: () -> Unit) {
    val launcher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    onHandled()
                }
            }

    LaunchedEffect(recoverableAction) {
        recoverableAction?.let { launcher.launch(IntentSenderRequest.Builder(it).build()) }
    }
}

/* -------------------------------------------
 * Top bar
 * ------------------------------------------- */
@Composable
private fun CleanupTopBar(
        isRightHandMode: Boolean,
        onToggleHandMode: () -> Unit,
        onTrashClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    Row(
            modifier = modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "Flash Cleanup", style = MaterialTheme.typography.headlineMedium)

            Box(
                    modifier =
                            Modifier.clip(RoundedCornerShape(50))
                                    .background(Color(0xFFF5F0EB))
                                    .clickable(onClick = onToggleHandMode)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                        text = if (isRightHandMode) "⇄ RH" else "⇄ LH",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Box(
                modifier =
                        Modifier.size(48.dp)
                                .clip(CircleShape)
                                .background(TagRed)
                                .clickable(onClick = onTrashClick),
                contentAlignment = Alignment.Center
        ) {
            Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Trash",
                    tint = TagRedText
            )
        }
    }
}

/* -------------------------------------------
 * Empty state
 * ------------------------------------------- */
@Composable
private fun CleanupEmptyState(onShuffleAgain: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(Color(0xFFF0EAE2)),
                contentAlignment = Alignment.Center
        ) {
            Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done",
                    tint = Color(0xFFA19D96),
                    modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
                text = "All Caught Up!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
                text = "You've reviewed all photos.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
                onClick = onShuffleAgain,
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                        ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(50.dp)
        ) {
            Text(
                    text = "Shuffle Again",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
            )
        }
    }
}

/* -------------------------------------------
 * Trash dialog
 * ------------------------------------------- */
@Composable
private fun TrashFullDialog(onGoToTrash: () -> Unit, onLater: () -> Unit) {
    AlertDialog(
            onDismissRequest = onLater,
            title = { Text("Trash Bin Full (100+)") },
            text = { Text("Your trash bin is getting full. Would you like to empty it now?") },
            confirmButton = { Button(onClick = onGoToTrash) { Text("Go to Trash") } },
            dismissButton = { TextButton(onClick = onLater) { Text("Later") } }
    )
}

/* -------------------------------------------
 * Swipe deck (refactored)
 * ------------------------------------------- */
@Composable
private fun PhotoSwipeDeck(
        photos: List<Photo>,
        currentIndex: Int,
        onIndexChange: (Int) -> Unit,
        isRightHandMode: Boolean,
        onKeep: (Photo) -> Unit,
        onDelete: (Photo) -> Unit,
        onFavorite: (Photo) -> Unit,
        modifier: Modifier = Modifier
) {
    val currentPhoto = photos.getOrNull(currentIndex) ?: return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val animator = remember { DeckAnimator() }

    var containerWidthPx by remember { mutableFloatStateOf(1f) }
    val thresholdPx by remember { derivedStateOf { containerWidthPx * 0.2f } }
    val velocityThreshold = 1000f

    fun resolveAction(offset: Float, velocity: Float): SwipeAction {
        val isRightSwipe = velocity > velocityThreshold || offset > thresholdPx
        val isLeftSwipe = velocity < -velocityThreshold || offset < -thresholdPx

        // Right-hand: Right=Next, Left=Prev
        // Left-hand : Left=Next, Right=Prev
        val isNextAction = if (isRightHandMode) isRightSwipe else isLeftSwipe
        val isPrevAction = if (isRightHandMode) isLeftSwipe else isRightSwipe

        return when {
            isNextAction -> SwipeAction.Next
            isPrevAction -> SwipeAction.Prev
            else -> SwipeAction.Cancel
        }
    }

    fun canPerform(action: SwipeAction): Boolean =
            when (action) {
                SwipeAction.Next -> currentIndex < photos.lastIndex
                SwipeAction.Prev -> currentIndex > 0
                SwipeAction.Cancel -> false
            }

    fun intendedExitDir(action: SwipeAction): Float {
        // +1 means fly to right, -1 means fly to left
        return when (action) {
            SwipeAction.Next -> if (isRightHandMode) +1f else -1f
            SwipeAction.Prev -> if (isRightHandMode) -1f else +1f
            SwipeAction.Cancel -> 0f
        }
    }

    fun bounceBack() {
        scope.launch { animator.dragOffset.animateTo(0f, BounceBackSpec) }
    }

    fun swipeToNext() {
        if (animator.isSettling) return
        val startIndex = currentIndex
        val targetIndex = startIndex + 1

        scope.launch {
            animator.isSettling = true
            animator.resetTransient()

            val dragX = animator.dragOffset.value
            val exitDir =
                    if (dragX > 0f) +1f
                    else if (dragX < 0f) -1f else intendedExitDir(SwipeAction.Next)

            // ghost = current card, starts at drag position
            animator.exitingPhoto = photos[startIndex]
            animator.exitingOffset.snapTo(dragX)
            animator.exitingAlpha.snapTo(1f)

            // incoming = next card, appears from center
            animator.incomingPhoto = photos[targetIndex]
            val progress = (abs(dragX) / containerWidthPx).coerceIn(0f, 1f)
            val eased = DeckEasing.transform(progress)
            animator.incomingScale.snapTo(0.92f + 0.08f * eased)
            animator.incomingAlpha.snapTo(eased)

            // reset drag, switch index immediately
            animator.dragOffset.snapTo(0f)
            onIndexChange(targetIndex)

            // animate: ghost flies out, incoming fades/scales in
            launch {
                animator.exitingOffset.animateTo(exitDir * containerWidthPx, ExitTween)
                animator.exitingPhoto = null
            }
            launch { animator.incomingAlpha.animateTo(1f, FadeTween) }
            launch {
                animator.incomingScale.animateTo(1f, IncomingSpringSpec)
                animator.incomingPhoto = null
                animator.isSettling = false
            }
        }
    }

    // ── PREV settle: commit prevGhost to center, under-card recedes ──
    fun commitPrev() {
        if (animator.isSettling) return
        val targetIndex = currentIndex - 1

        scope.launch {
            animator.isSettling = true
            animator.isDragging = false
            animator.dragOffset.snapTo(0f)

            // Stop any running animations to prevent conflicts
            animator.prevGhostOffset.stop()
            animator.underScale.stop()
            animator.underAlpha.stop()
            animator.underBlur.stop()

            // Dynamic duration based on remaining distance
            val remaining = abs(animator.prevGhostOffset.value)
            val fraction = (remaining / containerWidthPx).coerceIn(0f, 1f)
            val ghostDurationMs = (220 * fraction).toInt().coerceIn(80, 220)
            val underDurationMs = (ghostDurationMs * 0.55f).toInt().coerceIn(80, 120)

            // Ghost slides to center (clean, dynamic tween)
            launch {
                animator.prevGhostOffset.animateTo(
                        0f,
                        tween(ghostDurationMs, easing = FastOutSlowInEasing)
                )
            }
            // Under-card finishes receding (snappy)
            launch {
                animator.underAlpha.animateTo(
                        0.3f,
                        tween(underDurationMs, easing = FastOutSlowInEasing)
                )
            }
            launch {
                animator.underBlur.animateTo(
                        10f,
                        tween(underDurationMs, easing = FastOutSlowInEasing)
                )
            }
            animator.underScale.animateTo(
                    0.92f,
                    tween(underDurationMs + 30, easing = FastOutSlowInEasing)
            )

            // landed: switch index, then clear
            onIndexChange(targetIndex)
            animator.prevGhostPhoto = null
            animator.resetUnder()
            animator.isSettling = false
        }
    }

    // ── PREV cancel: Ghost back off-screen, under-card recovers ──
    fun cancelPrev() {
        scope.launch {
            animator.isSettling = true
            animator.isDragging = false
            animator.dragOffset.snapTo(0f)

            // Stop any running animations
            animator.prevGhostOffset.stop()
            animator.underScale.stop()
            animator.underAlpha.stop()
            animator.underBlur.stop()

            // Dynamic duration: how far ghost has to travel back
            val traveled = containerWidthPx - abs(animator.prevGhostOffset.value)
            val remaining = containerWidthPx - traveled
            val cancelDurationMs = (220 * (remaining / containerWidthPx)).toInt().coerceIn(150, 220)

            // Ghost slides back off-screen
            launch {
                animator.prevGhostOffset.animateTo(
                        -containerWidthPx,
                        tween(cancelDurationMs, easing = FastOutSlowInEasing)
                )
            }
            // Under-card recovers to normal
            launch {
                animator.underAlpha.animateTo(
                        1f,
                        tween(cancelDurationMs, easing = FastOutSlowInEasing)
                )
            }
            launch {
                animator.underBlur.animateTo(
                        0f,
                        tween(cancelDurationMs, easing = FastOutSlowInEasing)
                )
            }
            animator.underScale.animateTo(1f, tween(cancelDurationMs, easing = FastOutSlowInEasing))

            animator.prevGhostPhoto = null
            animator.resetUnder()
            animator.isSettling = false
        }
    }

    // ── Prev drag tracking: create/update prevGhost each frame ──
    val isPrevDragActive =
            animator.isDragging &&
                    !animator.isSettling &&
                    ((isRightHandMode && animator.rawDragOffset < 0) ||
                            (!isRightHandMode && animator.rawDragOffset > 0)) &&
                    currentIndex > 0

    // Create prevGhost when prev-intent drag starts
    LaunchedEffect(isPrevDragActive) {
        if (isPrevDragActive) {
            animator.prevGhostPhoto = photos.getOrNull(currentIndex - 1)
        } else if (!animator.isSettling) {
            animator.prevGhostPhoto = null
        }
    }

    // Update prevGhost offset + under-card effects each frame during prev drag
    if (isPrevDragActive && animator.prevGhostPhoto != null) {
        val absDrag = abs(animator.rawDragOffset).coerceIn(0f, containerWidthPx)
        val ghostX = -containerWidthPx + absDrag
        val prevProgress = (absDrag / containerWidthPx).coerceIn(0f, 1f)
        val prevEased = DeckEasing.transform(prevProgress)

        // Under-card (current) recedes into background
        val uScale = 1.0f - 0.08f * prevEased // 1.0 → 0.92
        val uAlpha = 1.0f - 0.7f * prevEased // 1.0 → 0.3
        val uBlur = 10f * prevEased // 0dp → 10dp

        LaunchedEffect(ghostX, uScale, uAlpha, uBlur) {
            animator.prevGhostOffset.snapTo(ghostX)
            animator.underScale.snapTo(uScale)
            animator.underAlpha.snapTo(uAlpha)
            animator.underBlur.snapTo(uBlur)
        }
    }

    BoxWithConstraints(
            modifier =
                    modifier.draggable(
                            state =
                                    rememberDraggableState { delta ->
                                        if (!animator.isSettling) animator.rawDragOffset += delta
                                    },
                            orientation = Orientation.Horizontal,
                            onDragStarted = {
                                if (animator.isSettling) return@draggable
                                animator.rawDragOffset = animator.dragOffset.value
                                animator.isDragging = true
                                scope.launch { animator.dragOffset.stop() }
                            },
                            onDragStopped = { velocity ->
                                if (animator.isSettling) return@draggable

                                scope.launch {
                                    // sync animatable with raw before deciding
                                    animator.dragOffset.snapTo(animator.rawDragOffset)

                                    val action = resolveAction(animator.dragOffset.value, velocity)

                                    if (action == SwipeAction.Prev && canPerform(action)) {
                                        // Prev: prevGhost is already visible
                                        val progress =
                                                abs(animator.dragOffset.value) / containerWidthPx
                                        val isPrevVelocity =
                                                if (isRightHandMode) velocity < -1500f
                                                else velocity > 1500f
                                        val shouldCommit = progress > 0.3f || isPrevVelocity
                                        if (shouldCommit) {
                                            commitPrev()
                                        } else {
                                            cancelPrev()
                                        }
                                    } else if (action == SwipeAction.Next && canPerform(action)) {
                                        animator.isDragging = false
                                        swipeToNext()
                                    } else {
                                        animator.isDragging = false
                                        bounceBack()
                                    }
                                }
                            }
                    ),
            contentAlignment = Alignment.Center
    ) {
        val canvasWidth = maxWidth
        val canvasHeight = maxHeight
        val canvasWidthPx = with(density) { canvasWidth.toPx() }
        SideEffect { containerWidthPx = canvasWidthPx.coerceAtLeast(1f) }

        // offset used for rendering (dragging shows raw; released shows animating)
        val rawOffset =
                when {
                    animator.isSettling -> 0f
                    animator.isDragging -> animator.rawDragOffset
                    else -> animator.dragOffset.value
                }

        // tiny epsilon clamp to avoid micro jitter
        val offsetVal = if (abs(rawOffset) < 0.5f) 0f else rawOffset
        val progress = (abs(offsetVal) / canvasWidthPx).coerceIn(0f, 1f)
        val easedProgress = DeckEasing.transform(progress)

        val isNextIntent = if (isRightHandMode) offsetVal > 0 else offsetVal < 0
        val isPrevIntent = if (isRightHandMode) offsetVal < 0 else offsetVal > 0

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

            /* -------- Layer 1: Preview (only for Next drag, disabled for Prev) -------- */
            val showPreview =
                    animator.isDragging &&
                            !animator.isSettling &&
                            animator.incomingPhoto == null &&
                            !isPrevIntent

            val previewIndex =
                    when {
                        showPreview && isNextIntent && currentIndex < photos.lastIndex ->
                                currentIndex + 1
                        else -> null
                    }

            if (previewIndex != null) {
                val previewPhoto = photos[previewIndex]
                val previewScale = 0.92f + 0.08f * easedProgress
                val previewAlpha = easedProgress
                val previewBlur = 10.dp * (1f - easedProgress)

                val (w, h) =
                        calculateCardSize(
                                canvasWidth,
                                canvasHeight,
                                previewPhoto.width,
                                previewPhoto.height
                        )

                PhotoFlashCard(
                        photo = previewPhoto,
                        blur = previewBlur,
                        modifier =
                                Modifier.size(w, h).graphicsLayer {
                                    scaleX = previewScale
                                    scaleY = previewScale
                                    alpha = previewAlpha
                                }
                )
            }

            /* -------- Layer 2: Current (drag/incoming + under-card for Prev) -------- */
            run {
                // If we are settling, check logic for incoming photo
                val isIncoming = animator.incomingPhoto?.id == currentPhoto.id
                val isPrevUnder = animator.prevGhostPhoto != null

                val scale =
                        when {
                            isIncoming -> animator.incomingScale.value
                            isPrevUnder -> animator.underScale.value
                            else -> 1f
                        }
                val alpha =
                        when {
                            isIncoming -> animator.incomingAlpha.value
                            isPrevUnder -> animator.underAlpha.value
                            else -> 1f
                        }
                val cardBlur = if (isPrevUnder) animator.underBlur.value.dp else 0.dp

                // Current card only moves for "next" direction; stays put for "prev"
                val translationX = if (animator.isSettling || isPrevIntent) 0f else offsetVal
                val rotationZ =
                        if (animator.isSettling || isPrevIntent) 0f else (translationX / 60f)

                val (w, h) =
                        calculateCardSize(
                                canvasWidth,
                                canvasHeight,
                                currentPhoto.width,
                                currentPhoto.height
                        )

                PhotoFlashCard(
                        photo = currentPhoto,
                        blur = cardBlur,
                        modifier =
                                Modifier.size(w, h).graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                    this.translationX = translationX
                                    this.rotationZ = rotationZ
                                }
                )
            }

            /* -------- Layer 3: Ghost (Next exit OR Prev slide-in) -------- */
            // Next ghost: flies out
            animator.exitingPhoto?.let { photo ->
                val (w, h) = calculateCardSize(canvasWidth, canvasHeight, photo.width, photo.height)
                PhotoFlashCard(
                        photo = photo,
                        blur = 0.dp,
                        modifier =
                                Modifier.size(w, h).graphicsLayer {
                                    translationX = animator.exitingOffset.value
                                    rotationZ = animator.exitingOffset.value / 60f
                                    alpha = animator.exitingAlpha.value
                                }
                )
            }
            // Prev ghost: slides in from side, clean (no blur/scale/alpha)
            animator.prevGhostPhoto?.let { photo ->
                val (w, h) = calculateCardSize(canvasWidth, canvasHeight, photo.width, photo.height)
                PhotoFlashCard(
                        photo = photo,
                        blur = 0.dp,
                        modifier =
                                Modifier.size(w, h).graphicsLayer {
                                    translationX = animator.prevGhostOffset.value
                                    rotationZ = animator.prevGhostOffset.value / 120f
                                }
                )
            }
        }

        ActionBar(
                onKeep = { onKeep(currentPhoto) },
                onDelete = { onDelete(currentPhoto) },
                onFavorite = { onFavorite(currentPhoto) },
                isFavorite = currentPhoto.isFavorite,
                enabled = !animator.dragOffset.isRunning && !animator.isSettling,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
    }
}

/* -------------------------------------------
 * Small reusable building blocks
 * ------------------------------------------- */
@Composable
private fun PhotoFlashCard(photo: Photo, modifier: Modifier = Modifier, blur: Dp = 0.dp) {
    val context = LocalContext.current
    FlashCard(modifier = modifier) {
        val imageModifier =
                if (blur > 0.dp) Modifier.fillMaxSize().blur(blur) else Modifier.fillMaxSize()

        AsyncImage(
                model =
                        remember(photo.uri) {
                            ImageRequest.Builder(context).data(photo.uri).crossfade(false).build()
                        },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = imageModifier
        )
    }
}

/* -------------------------------------------
 * Animator state holder
 * ------------------------------------------- */
@Stable
private class DeckAnimator {
    val dragOffset = Animatable(0f)
    var rawDragOffset by mutableFloatStateOf(0f)
    var isDragging by mutableStateOf(false)
    var isSettling by mutableStateOf(false)

    // Ghost exiting (used by Next)
    var exitingPhoto by mutableStateOf<Photo?>(null)
    val exitingOffset = Animatable(0f)
    val exitingAlpha = Animatable(1f)

    // Incoming (used by Next)
    var incomingPhoto by mutableStateOf<Photo?>(null)
    val incomingScale = Animatable(1f)
    val incomingAlpha = Animatable(1f)

    // Prev ghost: slides in from side (clean, position only)
    var prevGhostPhoto by mutableStateOf<Photo?>(null)
    val prevGhostOffset = Animatable(0f)

    // Under-card effects: current card recedes during Prev
    val underScale = Animatable(1f)
    val underAlpha = Animatable(1f)
    val underBlur = Animatable(0f) // stored as dp value (float)

    suspend fun resetUnder() {
        underScale.snapTo(1f)
        underAlpha.snapTo(1f)
        underBlur.snapTo(0f)
    }

    suspend fun resetTransient() {
        exitingPhoto = null
        incomingPhoto = null
        prevGhostPhoto = null
        exitingOffset.snapTo(0f)
        exitingAlpha.snapTo(1f)
        incomingScale.snapTo(1f)
        incomingAlpha.snapTo(1f)
        prevGhostOffset.snapTo(0f)
        resetUnder()
        rawDragOffset = 0f
    }
}

private enum class SwipeAction {
    Next,
    Prev,
    Cancel
}

/* -------------------------------------------
 * Shared animation specs & helpers
 * ------------------------------------------- */
private val DeckEasing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)

private val BounceBackSpec =
        spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)

private val IncomingSpringSpec =
        spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)

private val ExitTween = tween<Float>(durationMillis = 300)
private val FadeTween = tween<Float>(durationMillis = 200)

private fun calculateCardSize(
        canvasWidth: Dp,
        canvasHeight: Dp,
        photoWidth: Int,
        photoHeight: Int
): Pair<Dp, Dp> {
    val ratio =
            if (photoWidth > 0 && photoHeight > 0) photoWidth.toFloat() / photoHeight.toFloat()
            else 0.75f

    val canvasRatio = if (canvasHeight.value > 0f) canvasWidth.value / canvasHeight.value else 1f

    return if (ratio > canvasRatio) {
        val height = (canvasWidth.value / ratio).dp
        canvasWidth to height
    } else {
        val width = (canvasHeight.value * ratio).dp
        width to canvasHeight
    }
}

/* -------------------------------------------
 * Tag dialog (minor cleanup)
 * ------------------------------------------- */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TagManagementDialog(
        currentTags: List<String>,
        availableTags: List<String>,
        onDismiss: () -> Unit,
        onToggleTag: (String) -> Unit,
        onAddTag: (String) -> Unit
) {
    var newTagText by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Manage Tags", style = MaterialTheme.typography.titleLarge)

                Spacer(modifier = Modifier.height(16.dp))

                Text("Selected Tags:", style = MaterialTheme.typography.labelMedium)

                FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableTags.forEach { tag ->
                        val selected = currentTags.contains(tag)
                        FilterChip(
                                selected = selected,
                                onClick = { onToggleTag(tag) },
                                label = { Text(tag) },
                                leadingIcon =
                                        if (selected) {
                                            { Icon(Icons.Default.Check, contentDescription = null) }
                                        } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                            value = newTagText,
                            onValueChange = { newTagText = it },
                            label = { Text("New Tag") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                            onClick = {
                                val tag = newTagText.trim()
                                if (tag.isNotEmpty()) {
                                    onAddTag(tag)
                                    newTagText = ""
                                }
                            }
                    ) { Icon(Icons.Default.Add, contentDescription = "Add") }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Done") }
                }
            }
        }
    }
}

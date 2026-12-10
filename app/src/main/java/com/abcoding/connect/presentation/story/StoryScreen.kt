package com.abcoding.connect.presentation.story

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeExtraSmallplus
import com.abcoding.connect.presentation.ui.theme.SpaceExtraSmall
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.ui.theme.StatusBarIconsOverMedia
import com.abcoding.connect.presentation.ui.theme.StoryDismissDrag
import com.abcoding.connect.presentation.ui.theme.StoryProgressHeight
import com.abcoding.connect.presentation.util.Constants
import com.abcoding.connect.presentation.util.relativeTime

/** Fraction of the width, from the left, that steps back rather than forward. */
private const val PREVIOUS_TAP_FRACTION = 1f / 3f

/**
 * Full-screen stories. Each photo runs for [Constants.STORY_ITEM_DURATION_MS], then the
 * next, then the next person's; after the last it closes. Tap the left third to go back
 * and the rest to go on, hold to pause, pull down to close.
 */
@Composable
fun StoryScreen(
    navController: NavController,
    viewModel: StoryViewModel = hiltViewModel(),
) {
    StatusBarIconsOverMedia()

    var closed by remember { mutableStateOf(false) }
    val close = {
        if (!closed) {
            closed = true
            navController.popBackStack()
        }
    }
    val currentClose by rememberUpdatedState(close)

    val user = viewModel.currentUser
    val item = viewModel.currentItem
    if (user == null || item == null) {
        LaunchedEffect(Unit) { currentClose() }
        return
    }

    var pressed by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    val paused = pressed || dragging

    val progress = remember(viewModel.userIndex, viewModel.itemIndex) { Animatable(0f) }
    LaunchedEffect(viewModel.userIndex, viewModel.itemIndex) { viewModel.markCurrentSeen() }
    LaunchedEffect(progress, paused) {
        if (paused) return@LaunchedEffect
        // Resumes from where a press paused it rather than starting the item over.
        val remaining = ((1f - progress.value) * Constants.STORY_ITEM_DURATION_MS).toInt()
        progress.animateTo(1f, tween(durationMillis = remaining, easing = LinearEasing))
        if (!viewModel.next()) currentClose()
    }

    var dragY by remember { mutableFloatStateOf(0f) }
    val dismissPx = with(LocalDensity.current) { StoryDismissDrag.toPx() }
    val colors = ConnectTheme.colors
    val storyLabel = stringResource(R.string.story_of, user.username)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.mediaBackground)
            .graphicsLayer { translationY = dragY }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> dragY = (dragY + delta).coerceAtLeast(0f) },
                onDragStarted = { dragging = true },
                onDragStopped = {
                    if (dragY > dismissPx) {
                        currentClose()
                    } else {
                        animate(dragY, 0f) { value, _ -> dragY = value }
                        dragging = false
                    }
                },
            )
            .pointerInput(viewModel) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { offset ->
                        if (offset.x < size.width * PREVIOUS_TAP_FRACTION) {
                            viewModel.previous()
                        } else if (!viewModel.next()) {
                            currentClose()
                        }
                    },
                )
            }
    ) {
        RemoteImage(
            url = item.imageUrl,
            contentDescription = storyLabel,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(colors.mediaScrim, Color.Transparent)))
                .statusBarsPadding()
                .padding(SpaceSmall)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(SpaceExtraSmall)) {
                user.items.forEachIndexed { index, _ ->
                    val filled = when {
                        index < viewModel.itemIndex -> 1f
                        index == viewModel.itemIndex -> progress.value
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(StoryProgressHeight)
                            .clip(CircleShape)
                            .background(colors.onMedia.copy(alpha = Constants.STORY_TRACK_ALPHA))
                    ) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(filled)
                                .background(colors.onMedia)
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = SpaceSmall),
            ) {
                RemoteImage(
                    url = user.profilePictureUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(ProfilePictureSizeExtraSmallplus)
                        .clip(CircleShape),
                )
                Spacer(Modifier.width(SpaceSmall))
                Text(
                    text = user.username,
                    color = colors.onMedia,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(SpaceSmall))
                Text(
                    text = relativeTime(item.timestamp),
                    color = colors.onMedia.copy(alpha = Constants.STORY_META_ALPHA),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = close) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = colors.onMedia,
                    )
                }
            }
        }
    }
}

package com.abcoding.connect.presentation.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Message
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.ui.theme.ChatBubbleMaxWidth
import com.abcoding.connect.presentation.ui.theme.ChatBubbleRadius
import com.abcoding.connect.presentation.ui.theme.ComposerMinHeight
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeExtraSmallplus
import com.abcoding.connect.presentation.ui.theme.SharedPostImageHeight
import com.abcoding.connect.presentation.ui.theme.SharedPostWidth
import com.abcoding.connect.presentation.ui.theme.SpaceExtraSmall
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Constants
import com.abcoding.connect.presentation.util.Screen

/** One conversation: messages bottom-up, newest last, and a composer above the keyboard. */
@Composable
fun MessageScreen(
    navController: NavController,
    viewModel: MessageViewModel = hiltViewModel(),
) {
    val remote = viewModel.remote
    val openRemoteProfile = {
        navController.navigate(Screen.UserProfileScreen.createRoute(viewModel.remoteUserId))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        StandardToolbar(
            navController = navController,
            showBackArrow = true,
            title = {
                if (remote != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = openRemoteProfile),
                    ) {
                        RemoteImage(
                            url = remote.profilePictureUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(ProfilePictureSizeExtraSmallplus)
                                .clip(CircleShape),
                        )
                        Spacer(Modifier.width(SpaceSmall))
                        Text(text = remote.username, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        // Reversed, so the list rests on its newest message and a new one lands in view.
        LazyColumn(
            reverseLayout = true,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = SpaceMedium, vertical = SpaceSmall),
            verticalArrangement = Arrangement.spacedBy(SpaceExtraSmall),
        ) {
            items(viewModel.messages.asReversed(), key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    isOwn = message.fromId == viewModel.currentUserId,
                    sharedPost = message.sharedPostId?.let(viewModel::post),
                    onPostClick = { postId ->
                        navController.navigate(Screen.PostDetailScreen.createRoute(postId))
                    },
                )
            }
        }
        HorizontalDivider()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = SpaceSmall),
        ) {
            TextField(
                value = viewModel.draft,
                onValueChange = viewModel::onDraftChange,
                placeholder = { Text(stringResource(R.string.message_hint)) },
                maxLines = Constants.COMPOSER_MAX_LINES,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = ComposerMinHeight),
            )
            IconButton(onClick = viewModel::send, enabled = viewModel.draft.isNotBlank()) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.send),
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: Message,
    isOwn: Boolean,
    sharedPost: Post?,
    onPostClick: (String) -> Unit,
) {
    val container = if (isOwn) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = if (isOwn) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        val bubble = Modifier
            .widthIn(max = ChatBubbleMaxWidth)
            .clip(RoundedCornerShape(ChatBubbleRadius))
            .background(container)
        val postId = message.sharedPostId
        if (postId != null) {
            SharedPost(
                post = sharedPost,
                contentColor = content,
                modifier = bubble
                    .width(SharedPostWidth)
                    .clickable { onPostClick(postId) },
            )
        } else {
            Text(
                text = message.text,
                color = content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = bubble.padding(horizontal = SpaceMedium, vertical = SpaceSmall),
            )
        }
    }
}

/** A post sent into the chat: who posted it, the photo and the start of the caption. */
@Composable
private fun SharedPost(post: Post?, contentColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        if (post == null) {
            Text(
                text = stringResource(R.string.post_unavailable),
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(SpaceMedium),
            )
            return@Column
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(SpaceSmall),
        ) {
            RemoteImage(
                url = post.profilePictureUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(ProfilePictureSizeExtraSmallplus)
                    .clip(CircleShape),
            )
            Spacer(Modifier.width(SpaceSmall))
            Text(
                text = post.username,
                color = contentColor,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RemoteImage(
            url = post.imageUrl,
            contentDescription = stringResource(R.string.post_image),
            modifier = Modifier
                .fillMaxWidth()
                .height(SharedPostImageHeight),
        )
        if (post.description.isNotBlank()) {
            Text(
                text = post.description,
                color = contentColor,
                style = MaterialTheme.typography.bodySmall,
                maxLines = Constants.SHARED_POST_CAPTION_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(SpaceSmall),
            )
        }
    }
}

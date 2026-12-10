package com.abcoding.connect.presentation.post_details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Comment
import com.abcoding.connect.presentation.components.ActionButtons
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.components.SendToSheet
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.person_list.PersonListKind
import com.abcoding.connect.presentation.ui.theme.ComposerMinHeight
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.PostImageHeight
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeExtraSmallplus
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Constants
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.relativeTime

@Composable
fun PostDetailScreen(
    navController: NavController,
    viewModel: PostDetailViewModel = hiltViewModel(),
) {
    val post = viewModel.post
    val commentFocus = remember { FocusRequester() }
    var sendTo by rememberSaveable { mutableStateOf(false) }
    val openProfile = { userId: String ->
        navController.navigate(Screen.UserProfileScreen.createRoute(userId))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        StandardToolbar(
            navController = navController,
            title = {
                Text(text = stringResource(id = R.string.your_feed))
            },
            modifier = Modifier.fillMaxWidth(),
            showBackArrow = true,
        )
        if (post == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.post_unavailable),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { openProfile(post.userId) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RemoteImage(
                            url = post.profilePictureUrl,
                            contentDescription = stringResource(R.string.profile_image),
                            modifier = Modifier
                                .size(ProfilePictureSizeExtraSmallplus)
                                .clip(CircleShape),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = post.username,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }

                    RemoteImage(
                        url = post.imageUrl,
                        contentDescription = stringResource(R.string.post_image),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PostImageHeight)
                            .clip(MaterialTheme.shapes.extraSmall)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                    ) {
                        ActionButtons(
                            isLiked = post.isLiked,
                            onLikeClick = { viewModel.toggleLike() },
                            onCommentClick = { commentFocus.requestFocus() },
                            onShareClick = { sendTo = true },
                        )
                    }

                    // Hidden at zero: it opens the list of likers, and there would be none.
                    if (post.likeCount > 0) {
                        Spacer(modifier = Modifier.height(SpaceSmall))
                        Text(
                            text = pluralStringResource(
                                id = R.plurals.liked_by_x_people,
                                count = post.likeCount,
                                post.likeCount
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.PersonListScreen.createRoute(PersonListKind.Likes, post.id))
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(SpaceSmall))
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(SpaceSmall))
                }
            }
            items(viewModel.comments, key = { it.id }) { comment ->
                Comment(
                    comment = comment,
                    onLikeClick = { viewModel.toggleCommentLike(comment) },
                    onAuthorClick = { openProfile(comment.userId) },
                )
                Spacer(modifier = Modifier.height(SpaceSmall))
            }
        }
        HorizontalDivider()
        CommentComposer(
            text = viewModel.draft,
            onTextChange = viewModel::onDraftChange,
            onSend = viewModel::sendComment,
            focusRequester = commentFocus,
        )
    }

    if (post != null) {
        LaunchedEffect(Unit) {
            if (viewModel.consumeFocusRequest()) commentFocus.requestFocus()
        }
    }
    if (sendTo && post != null) {
        SendToSheet(postId = post.id, onDismiss = { sendTo = false })
    }
}

/** The bottom bar of a post: write a comment, then Post. Sits above the keyboard. */
@Composable
private fun CommentComposer(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    focusRequester: FocusRequester,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = SpaceSmall),
    ) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = { Text(stringResource(R.string.add_a_comment)) },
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
                .heightIn(min = ComposerMinHeight)
                .focusRequester(focusRequester),
        )
        TextButton(onClick = onSend, enabled = text.isNotBlank()) {
            Text(stringResource(R.string.post))
        }
    }
}

@Composable
fun Comment(
    comment: Comment,
    onLikeClick: () -> Unit,
    onAuthorClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpaceMedium)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onAuthorClick),
                ) {
                    RemoteImage(
                        url = comment.profilePictureUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .clip(CircleShape)
                            .size(ProfilePictureSizeExtraSmallplus),
                    )
                    Spacer(modifier = Modifier.width(SpaceSmall))
                    Text(
                        text = comment.username,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Text(
                    text = relativeTime(comment.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(SpaceMedium))
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = comment.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(9f)
                )
                Spacer(modifier = Modifier.width(SpaceMedium))
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        tint = if (comment.isLiked) {
                            ConnectTheme.colors.like
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        contentDescription = if (comment.isLiked) {
                            stringResource(id = R.string.unlike)
                        } else stringResource(id = R.string.like),
                    )
                }
            }
            if (comment.likeCount > 0) {
                Spacer(modifier = Modifier.height(SpaceMedium))
                Text(
                    text = pluralStringResource(
                        id = R.plurals.liked_by_x_people,
                        count = comment.likeCount,
                        comment.likeCount
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

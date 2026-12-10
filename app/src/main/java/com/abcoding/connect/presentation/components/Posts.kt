package com.abcoding.connect.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.PostImageHeight
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeExtraSmallplus
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Constants

/** A post as the profile lists it. Every part of it does something: nothing is decoration. */
@Composable
fun Post(
    post: Post,
    onPostClick: () -> Unit,
    onUsernameClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
    showProfileImage: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(SpaceSmall)
            .clickable(onClick = onPostClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpaceSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showProfileImage) {
                RemoteImage(
                    url = post.profilePictureUrl,
                    contentDescription = stringResource(R.string.profile_image),
                    modifier = Modifier
                        .size(ProfilePictureSizeExtraSmallplus)
                        .clip(CircleShape)
                        .clickable(onClick = onUsernameClick),
                )
                Spacer(modifier = Modifier.width(SpaceSmall))
            }
            Text(
                text = post.username,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.clickable(onClick = onUsernameClick)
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
                .padding(SpaceSmall),
        ) {
            ActionButtons(
                isLiked = post.isLiked,
                onLikeClick = { onLikeClick() },
                onCommentClick = onCommentClick,
                onShareClick = onShareClick,
            )
        }

        Spacer(modifier = Modifier.height(SpaceSmall))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Each count is left out at zero, as on the feed; the empty Spacer keeps the
            // comment count at the end when there are no likes.
            if (post.likeCount > 0) {
                Text(
                    text = pluralStringResource(
                        id = R.plurals.liked_by_x_people,
                        count = post.likeCount,
                        post.likeCount
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Spacer(modifier = Modifier)
            }
            if (post.commentCount > 0) {
                Text(
                    text = pluralStringResource(
                        id = R.plurals.x_comments,
                        count = post.commentCount,
                        post.commentCount
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(SpaceSmall))
        val readMore = stringResource(id = R.string.read_more)
        val readMoreColor = MaterialTheme.colorScheme.onSurfaceVariant
        Text(
            text = buildAnnotatedString {
                append(post.description)
                // Without the space the link ran into the text: "voluptua...Read more".
                append(" ")
                withStyle(SpanStyle(color = readMoreColor)) {
                    append(readMore)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Ellipsis,
            maxLines = Constants.MAX_POST_DESCRIPTION_LINES
        )
    }
}

@Composable
fun ActionButtons(
    modifier: Modifier = Modifier,
    isLiked: Boolean = false,
    onLikeClick: (Boolean) -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        IconButton(
            onClick = {
                onLikeClick(!isLiked)
            },
            modifier = modifier.size(Constants.iconSize)
        ) {
            Icon(
                imageVector = if (isLiked) {
                    Icons.Filled.Favorite
                } else {
                    Icons.Outlined.FavoriteBorder
                },
                tint = if (isLiked) {
                    ConnectTheme.colors.like
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                contentDescription = if (isLiked) {
                    stringResource(id = R.string.unlike)
                } else {
                    stringResource(id = R.string.like)
                }
            )
        }
        Spacer(modifier = Modifier.width(SpaceMedium))
        IconButton(
            onClick = onCommentClick,
            modifier = modifier.size(Constants.iconSize)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Comment,
                contentDescription = stringResource(id = R.string.comment),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.width(SpaceMedium))
        IconButton(
            onClick = onShareClick,
            modifier = modifier.size(Constants.iconSize)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(id = R.string.share),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

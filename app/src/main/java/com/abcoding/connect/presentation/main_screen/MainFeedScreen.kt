package com.abcoding.connect.presentation.main_screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.UserStories
import com.abcoding.connect.presentation.components.LocalBottomBarClearance
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.components.SendToSheet
import com.abcoding.connect.presentation.person_list.PersonListKind
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.FeedActionButtonSize
import com.abcoding.connect.presentation.ui.theme.FeedActionIconSize
import com.abcoding.connect.presentation.ui.theme.FeedAvatarSize
import com.abcoding.connect.presentation.ui.theme.FeedHeaderIconSize
import com.abcoding.connect.presentation.ui.theme.FeedImageHeight
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.StoryAddBadgeBorder
import com.abcoding.connect.presentation.ui.theme.StoryAddBadgeSize
import com.abcoding.connect.presentation.ui.theme.StoryCircleSize
import com.abcoding.connect.presentation.ui.theme.StoryLabelWidth
import com.abcoding.connect.presentation.ui.theme.StoryRingGap
import com.abcoding.connect.presentation.ui.theme.StoryRingWidth
import com.abcoding.connect.presentation.ui.theme.WordmarkStyle
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.relativeTime

@Composable
fun MainFeedScreen(
    navController: NavController,
    viewModel: MainFeedViewModel = hiltViewModel(),
) {
    var optionsFor by remember { mutableStateOf<Post?>(null) }
    var deleteFor by remember { mutableStateOf<Post?>(null) }
    var sendFor by rememberSaveable { mutableStateOf<String?>(null) }

    val pickStory = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.addStory(uri.toString())
    }
    val addStory = { pickStory.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    val openProfile = { userId: String ->
        navController.navigate(Screen.UserProfileScreen.createRoute(userId))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky header. Its background runs up behind the status bar and only the row
        // is inset, so the status bar is a continuation of the header.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(id = R.string.app_name),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = WordmarkStyle,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpaceMedium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.activity),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .size(FeedHeaderIconSize)
                            .clickable { navController.navigate(Screen.ActivityScreen.route) }
                    )
                    Icon(
                        Icons.AutoMirrored.Outlined.Send,
                        contentDescription = stringResource(R.string.chat),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .size(FeedHeaderIconSize)
                            .clickable { navController.navigate(Screen.ChatScreen.route) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LocalBottomBarClearance.current + SpaceMedium)
        ) {
            // Circular Story Rings
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.stories, key = { it.userId }) { story ->
                        val isOwn = story.userId == viewModel.currentUserId
                        StoryCircle(
                            story = story,
                            isOwn = isOwn,
                            onOpen = {
                                if (story.items.isEmpty()) {
                                    addStory()
                                } else {
                                    navController.navigate(Screen.StoryScreen.createRoute(story.userId))
                                }
                            },
                            onAdd = addStory,
                        )
                    }
                }
            }

            // Standard Edge-to-Edge Feed
            items(viewModel.posts, key = { it.id }) { post ->
                EditorialPostCard(
                    post = post,
                    onAuthor = { openProfile(post.userId) },
                    onMore = { optionsFor = post },
                    onOpen = { navController.navigate(Screen.PostDetailScreen.createRoute(post.id)) },
                    onLike = { viewModel.toggleLike(post) },
                    onComment = {
                        navController.navigate(Screen.PostDetailScreen.createRoute(post.id, focusComment = true))
                    },
                    onShare = { sendFor = post.id },
                    onSave = { viewModel.toggleSave(post) },
                    onLikes = {
                        navController.navigate(Screen.PersonListScreen.createRoute(PersonListKind.Likes, post.id))
                    },
                )
            }
        }
    }

    optionsFor?.let { post ->
        val isFollowing = viewModel.isFollowing(post.userId)
        PostOptionsSheet(
            post = post,
            isFollowingAuthor = isFollowing,
            onDismiss = { optionsFor = null },
            onShare = {
                optionsFor = null
                sendFor = post.id
            },
            onToggleFollow = {
                viewModel.setFollowing(post.userId, !isFollowing)
                optionsFor = null
            },
            onDelete = {
                optionsFor = null
                deleteFor = post
            },
        )
    }
    deleteFor?.let { post ->
        DeletePostDialog(
            onConfirm = {
                viewModel.deletePost(post.id)
                deleteFor = null
            },
            onDismiss = { deleteFor = null },
        )
    }
    sendFor?.let { postId ->
        SendToSheet(postId = postId, onDismiss = { sendFor = null })
    }
}

/**
 * One person's story in the row. Unseen items ring it in the accent. The current user's
 * own circle carries a **+** that adds a photo; with nothing posted yet, the whole
 * circle does.
 */
@Composable
private fun StoryCircle(
    story: UserStories,
    isOwn: Boolean,
    onOpen: () -> Unit,
    onAdd: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val ringBrush = if (story.hasUnseen) {
            Brush.linearGradient(ConnectTheme.colors.storyRingUnseen)
        } else {
            SolidColor(ConnectTheme.colors.storyRingSeen)
        }
        val label = if (isOwn) stringResource(R.string.your_story) else story.username

        Box(modifier = Modifier.size(StoryCircleSize)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(StoryRingWidth, ringBrush, CircleShape)
                    .clickable(onClick = onOpen)
                    .padding(StoryRingGap)
            ) {
                RemoteImage(
                    url = story.profilePictureUrl,
                    // Says what a tap does: "Your story's story" read oddly, and with
                    // nothing posted yet, the circle adds one.
                    contentDescription = when {
                        !isOwn -> stringResource(R.string.story_of, story.username)
                        story.items.isEmpty() -> stringResource(R.string.add_to_story)
                        else -> stringResource(R.string.your_story)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            if (isOwn) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(StoryAddBadgeSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(StoryAddBadgeBorder, MaterialTheme.colorScheme.background, CircleShape)
                        .clickable(onClick = onAdd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_to_story),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(StoryLabelWidth)
        )
    }
}

@Composable
private fun EditorialPostCard(
    post: Post,
    onAuthor: () -> Unit,
    onMore: () -> Unit,
    onOpen: () -> Unit,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onLikes: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Post Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onAuthor),
            ) {
                RemoteImage(
                    url = post.profilePictureUrl,
                    contentDescription = stringResource(R.string.profile_image),
                    modifier = Modifier
                        .size(FeedAvatarSize)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = post.username,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Icon(
                Icons.Default.MoreHoriz,
                contentDescription = stringResource(R.string.more_options),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable(onClick = onMore),
            )
        }

        // Edge-to-Edge Image
        RemoteImage(
            url = post.imageUrl,
            contentDescription = stringResource(R.string.post_image),
            modifier = Modifier
                .fillMaxWidth()
                .height(FeedImageHeight)
                .clickable(onClick = onOpen)
        )

        // Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLike, modifier = Modifier.size(FeedActionButtonSize)) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(if (post.isLiked) R.string.unlike else R.string.like),
                    tint = if (post.isLiked) ConnectTheme.colors.like else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onComment, modifier = Modifier.size(FeedActionButtonSize)) {
                Icon(
                    Icons.AutoMirrored.Outlined.Comment,
                    contentDescription = stringResource(R.string.comment),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(FeedActionIconSize)
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onShare, modifier = Modifier.size(FeedActionButtonSize)) {
                Icon(
                    Icons.AutoMirrored.Outlined.Send,
                    contentDescription = stringResource(R.string.share),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(FeedActionIconSize)
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSave, modifier = Modifier.size(FeedActionButtonSize)) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = stringResource(if (post.isSaved) R.string.unsave else R.string.save),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Likes & Caption
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            // Hidden at zero, like "View all": it opens the list of likers.
            if (post.likeCount > 0) {
                Text(
                    text = pluralStringResource(id = R.plurals.x_likes, count = post.likeCount, post.likeCount),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.clickable(onClick = onLikes),
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)) {
                        append(post.username)
                    }
                    append("  ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                        append(post.description)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(onClick = onOpen),
            )
            if (post.commentCount > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(
                        id = R.plurals.view_all_x_comments,
                        count = post.commentCount,
                        post.commentCount,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable(onClick = onOpen),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = relativeTime(post.timestamp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

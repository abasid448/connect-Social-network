package com.abcoding.connect.presentation.profile_screen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Profile
import com.abcoding.connect.presentation.components.LocalBottomBarClearance
import com.abcoding.connect.presentation.components.Post
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.components.SendToSheet
import com.abcoding.connect.presentation.person_list.PersonListKind
import com.abcoding.connect.presentation.profile_screen.components.BannerSection
import com.abcoding.connect.presentation.profile_screen.components.LinkKind
import com.abcoding.connect.presentation.profile_screen.components.ProfileHeaderSection
import com.abcoding.connect.presentation.profile_screen.components.ProfileLink
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeLarge
import com.abcoding.connect.presentation.ui.theme.SpaceLarge
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.ui.theme.StatusBarIconsOverMedia
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.toPx
import kotlinx.coroutines.launch

/** The list's items before the first post: the spacer under the banner, and the header. */
private const val FIRST_POST_INDEX = 2

@Composable
fun ProfileScreen(
    navController: NavController,
    profilePictureSize: Dp = ProfilePictureSizeLarge,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val lazyListState = rememberLazyListState()
    val toolbarState = viewModel.toolbarState.value
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var sendFor by rememberSaveable { mutableStateOf<String?>(null) }

    val iconHorizontalCenterLength =
        (LocalConfiguration.current.screenWidthDp.dp.toPx() / 4f -
                (profilePictureSize / 4f).toPx() -
                SpaceSmall.toPx()) / 2f
    // The banner runs up behind the status bar, so the status bar is the photo rather
    // than a strip of background above it. It grows by the status bar's height, expanded
    // and collapsed alike; the picture and the icons are placed against the part below
    // the status bar, so their offsets keep using the bar's own height.
    StatusBarIconsOverMedia()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val iconSizeExpanded = 35.dp
    val collapsedBarHeight = 75.dp
    val toolbarHeightCollapsed = collapsedBarHeight + statusBarHeight
    val imageCollapsedOffsetY = remember {
        (collapsedBarHeight - profilePictureSize / 2f) / 2f
    }
    val iconCollapsedOffsetY = remember {
        (collapsedBarHeight - iconSizeExpanded) / 2f
    }
    val bannerHeight = (LocalConfiguration.current.screenWidthDp / 2.5f).dp + statusBarHeight
    // Not remembered: the status-bar inset can still be zero on the first frame.
    val toolbarHeightExpanded = bannerHeight + profilePictureSize
    // The status bar's height cancels out of this, so it is safe to keep.
    val maxOffset = remember {
        toolbarHeightExpanded - toolbarHeightCollapsed
    }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if(delta > 0f && lazyListState.firstVisibleItemIndex != 0) {
                    return Offset.Zero
                }
                val newOffset = viewModel.toolbarState.value.toolbarOffsetY + delta
                viewModel.setToolbarOffsetY(newOffset.coerceIn(
                    minimumValue = -maxOffset.toPx(),
                    maximumValue = 0f
                ))
                viewModel.setExpandedRatio((viewModel.toolbarState.value.toolbarOffsetY + maxOffset.toPx()) / maxOffset.toPx())
                return Offset.Zero
            }
        }
    }

    val profile = viewModel.profile ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.profile_unavailable),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    val openList = { kind: PersonListKind ->
        navController.navigate(Screen.PersonListScreen.createRoute(kind, profile.userId))
    }
    val openProfile = { userId: String ->
        navController.navigate(Screen.UserProfileScreen.createRoute(userId))
    }
    val editProfile = { navController.navigate(Screen.EditProfileScreen.route) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            state = lazyListState,
            contentPadding = PaddingValues(bottom = LocalBottomBarClearance.current),
        ) {
            item {
                Spacer(modifier = Modifier.height(
                    toolbarHeightExpanded - profilePictureSize / 2f
                ))
            }
            item {
                ProfileHeaderSection(
                    profile = profile,
                    onEditClick = editProfile,
                    onFollowersClick = { openList(PersonListKind.Followers) },
                    onFollowingClick = { openList(PersonListKind.Following) },
                    onPostsClick = {
                        if (viewModel.posts.isEmpty()) return@ProfileHeaderSection
                        // The banner collapses only for a drag; for a jump, collapse it first
                        // and stop the post just under it.
                        viewModel.setToolbarOffsetY(-maxOffset.toPx())
                        viewModel.setExpandedRatio(0f)
                        scope.launch {
                            lazyListState.animateScrollToItem(
                                index = FIRST_POST_INDEX,
                                scrollOffset = -toolbarHeightCollapsed.toPx().toInt(),
                            )
                        }
                    },
                    onFollowClick = viewModel::toggleFollow,
                    onMessageClick = {
                        navController.navigate(Screen.MessageScreen.createRoute(profile.userId))
                    },
                )
            }
            if (viewModel.posts.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.no_posts_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpaceLarge),
                    )
                }
            }
            items(viewModel.posts, key = { it.id }) { post ->
                Spacer(
                    modifier = Modifier
                        .height(SpaceMedium)
                )
                Post(
                    post = post,
                    showProfileImage = false,
                    onPostClick = {
                        navController.navigate(Screen.PostDetailScreen.createRoute(post.id))
                    },
                    onUsernameClick = { openProfile(post.userId) },
                    onLikeClick = { viewModel.toggleLike(post) },
                    onCommentClick = {
                        navController.navigate(Screen.PostDetailScreen.createRoute(post.id, focusComment = true))
                    },
                    onShareClick = { sendFor = post.id },
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
        ) {
            BannerSection(
                bannerUrl = profile.bannerUrl,
                skills = profile.topSkills,
                links = profile.bannerLinks(),
                onLinkClick = { link ->
                    val url = link.url
                    if (url == null) {
                        // Only the owner sees unset links: tapping one is how to set it.
                        editProfile()
                    } else {
                        // Nothing installed can open it: nothing to do.
                        runCatching { uriHandler.openUri(url) }
                    }
                },
                topInset = statusBarHeight,
                modifier = Modifier
                    .height(
                        (bannerHeight * toolbarState.expandedRatio).coerceIn(
                            minimumValue = toolbarHeightCollapsed,
                            maximumValue = bannerHeight
                        )
                    ),
                leftIconModifier = Modifier
                    .graphicsLayer {
                        translationY = (1f - toolbarState.expandedRatio) *
                                -iconCollapsedOffsetY.toPx()
                        translationX = (1f - toolbarState.expandedRatio) *
                                iconHorizontalCenterLength
                    },
                rightIconModifier = Modifier
                    .graphicsLayer {
                        translationY = (1f - toolbarState.expandedRatio) *
                                -iconCollapsedOffsetY.toPx()
                        translationX = (1f - toolbarState.expandedRatio) *
                                -iconHorizontalCenterLength
                    }
            )
            RemoteImage(
                url = profile.profilePictureUrl,
                contentDescription = stringResource(id = R.string.profile_image),
                modifier = Modifier
                    .align(CenterHorizontally)
                    .graphicsLayer {
                        translationY = -profilePictureSize.toPx() / 2f -
                                (1f - toolbarState.expandedRatio) * imageCollapsedOffsetY.toPx()
                        transformOrigin = TransformOrigin(
                            pivotFractionX = 0.5f,
                            pivotFractionY = 0f
                        )
                        val scale = 0.5f + toolbarState.expandedRatio * 0.5f
                        scaleX = scale
                        scaleY = scale
                    }
                    .size(profilePictureSize)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape,

                    )
            )
        }
        if (viewModel.openedFromRoute) {
            // A scrim behind the arrow: the banner is any photo, and a white arrow alone
            // vanishes on a light one.
            IconButton(
                onClick = { navController.navigateUp() },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = ConnectTheme.colors.mediaScrim,
                ),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(SpaceSmall)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = ConnectTheme.colors.onMedia,
                )
            }
        }
    }

    sendFor?.let { postId ->
        SendToSheet(postId = postId, onDismiss = { sendFor = null })
    }
}

/** The owner sees all three links, set or not; anyone else sees only the ones that are set. */
private fun Profile.bannerLinks(): List<ProfileLink> = listOf(
    ProfileLink(LinkKind.GitHub, gitHubUrl),
    ProfileLink(LinkKind.Instagram, instagramUrl),
    ProfileLink(LinkKind.LinkedIn, linkedInUrl),
).filter { isOwnProfile || it.url != null }

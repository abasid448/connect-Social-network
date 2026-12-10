package com.abcoding.connect.presentation.person_list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.presentation.components.FollowToggleIcon
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.components.UserProfileItem
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Screen

/** Followers, following, or who liked a post: each row opens the profile, the icon follows. */
@Composable
fun PersonListScreen(
    navController: NavController,
    viewModel: PersonListViewModel = hiltViewModel(),
) {
    Column(modifier = Modifier.fillMaxSize()) {
        StandardToolbar(
            navController = navController,
            showBackArrow = true,
            title = {
                Text(
                    text = stringResource(
                        when (viewModel.kind) {
                            PersonListKind.Followers -> R.string.followers
                            PersonListKind.Following -> R.string.following
                            PersonListKind.Likes -> R.string.liked_by
                        }
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (viewModel.people.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_one_here_yet),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(vertical = SpaceSmall),
        ) {
            items(viewModel.people, key = { it.userId }) { user ->
                UserProfileItem(
                    user = user,
                    onItemClick = {
                        navController.navigate(Screen.UserProfileScreen.createRoute(user.userId))
                    },
                    actionIcon = if (user.userId == viewModel.currentUserId) null else {
                        { FollowToggleIcon(isFollowing = user.isFollowing) }
                    },
                    onActionItemClick = { viewModel.toggleFollow(user) },
                )
            }
        }
    }
}

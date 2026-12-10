package com.abcoding.connect.presentation.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.abcoding.connect.presentation.components.LocalBottomBarClearance
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.R
import com.abcoding.connect.presentation.components.StandardTextField
import com.abcoding.connect.presentation.components.StandardTextFieldSmall
import com.abcoding.connect.presentation.components.FollowToggleIcon
import com.abcoding.connect.presentation.components.UserProfileItem
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.ui.theme.IconSizeMedium
import com.abcoding.connect.presentation.ui.theme.SpaceLarge
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.states.StandardTextFieldState

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StandardToolbar(
                navController = navController,
                showBackArrow = true,
                title = {
                    StandardTextFieldSmall(
                        modifier = Modifier
                            .fillMaxWidth(),
                        text = viewModel.searchState.value.text,
                        hint = stringResource(id = R.string.search),
                        error = viewModel.searchState.value.error,
                        leadingIcon = Icons.Default.Search,
                        onValueChange = {
                            viewModel.setSearchState(
                                StandardTextFieldState(text = it)
                            )
                        }

                    )
                },

                )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(SpaceSmall)
        ) {

            Spacer(modifier = Modifier.height(SpaceSmall))
            if (viewModel.results.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_users_found),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpaceLarge),
                    textAlign = TextAlign.Center,
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = LocalBottomBarClearance.current),
            ) {
                items(viewModel.results, key = { it.userId }) { user ->
                    UserProfileItem(
                        user = user,
                        onItemClick = {
                            navController.navigate(Screen.UserProfileScreen.createRoute(user.userId))
                        },
                        actionIcon = { FollowToggleIcon(isFollowing = user.isFollowing) },
                        onActionItemClick = { viewModel.toggleFollow(user) },
                    )
                    Spacer(modifier = Modifier.height(SpaceMedium))
                }
            }
        }
    }
}

@Preview
@Composable
fun Preview() {
    val navController = rememberNavController()
    SearchScreen(navController = navController)
}
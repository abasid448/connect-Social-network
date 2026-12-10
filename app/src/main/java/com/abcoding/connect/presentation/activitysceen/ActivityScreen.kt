package com.abcoding.connect.presentation.activitysceen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.abcoding.connect.presentation.activitysceen.component.ActivityItem
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.util.Screen

@Composable
fun ActivityScreen(
    navController: NavController,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        StandardToolbar(
            navController = navController,
            title = {
                // Was titled "Your feed" — a copy of the post screen's title.
                Text(text = stringResource(id = R.string.your_activity))
            },
            modifier = Modifier.fillMaxWidth(),
            showBackArrow = true,
        )
        if (viewModel.activities.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_activity_yet),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(SpaceMedium)
        ) {
            items(viewModel.activities, key = { it.id }) { activity ->
                ActivityItem(
                    activity = activity,
                    onClick = {
                        when (val target = viewModel.target(activity)) {
                            is ActivityTarget.Profile ->
                                navController.navigate(Screen.UserProfileScreen.createRoute(target.userId))
                            is ActivityTarget.Post ->
                                navController.navigate(Screen.PostDetailScreen.createRoute(target.postId))
                            ActivityTarget.None -> Unit
                        }
                    },
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
            }
        }
    }
}

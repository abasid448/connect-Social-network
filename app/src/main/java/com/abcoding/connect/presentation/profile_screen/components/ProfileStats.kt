package com.abcoding.connect.presentation.profile_screen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Profile
import com.abcoding.connect.presentation.ui.theme.SpaceLarge
import com.abcoding.connect.presentation.ui.theme.SpaceSmall

@Composable
fun ProfileStats(
    profile: Profile,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit,
    onPostsClick: () -> Unit,
    onFollowClick: () -> Unit,
    onMessageClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileNumber(
            number = profile.followerCount,
            text = stringResource(id = R.string.followers),
            onClick = onFollowersClick,
        )
        Spacer(modifier = Modifier.width(SpaceLarge))
        ProfileNumber(
            number = profile.followingCount,
            text = stringResource(id = R.string.following),
            onClick = onFollowingClick,
        )
        Spacer(modifier = Modifier.width(SpaceLarge))
        ProfileNumber(
            number = profile.postCount,
            text = stringResource(id = R.string.posts),
            onClick = onPostsClick,
        )
        // Follow is for someone else's profile; the condition was inverted, which put an
        // "Unfollow" button on the user's own profile.
        if (!profile.isOwnProfile) {
            Spacer(modifier = Modifier.width(SpaceLarge))
            Button(
                onClick = onFollowClick,
                colors = if (profile.isFollowing) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(
                    text = if (profile.isFollowing) {
                        stringResource(id = R.string.unfollow)
                    } else stringResource(id = R.string.follow),
                )
            }
            Spacer(modifier = Modifier.width(SpaceSmall))
            OutlinedIconButton(onClick = onMessageClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = stringResource(R.string.message),
                )
            }
        }
    }
}

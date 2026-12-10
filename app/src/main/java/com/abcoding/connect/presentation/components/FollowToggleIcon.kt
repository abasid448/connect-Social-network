package com.abcoding.connect.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abcoding.connect.R
import com.abcoding.connect.presentation.ui.theme.IconSizeMedium

/** A person row's action: follow them, or — already following — unfollow. */
@Composable
fun FollowToggleIcon(isFollowing: Boolean) {
    Icon(
        imageVector = if (isFollowing) Icons.Default.PersonRemove else Icons.Default.PersonAdd,
        contentDescription = stringResource(if (isFollowing) R.string.unfollow else R.string.follow),
        tint = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.size(IconSizeMedium),
    )
}

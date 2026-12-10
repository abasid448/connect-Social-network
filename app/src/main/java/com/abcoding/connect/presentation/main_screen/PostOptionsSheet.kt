package com.abcoding.connect.presentation.main_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.ui.theme.SpaceMedium

/** A feed post's `⋯`: share it, follow or unfollow its author, or delete it if it's yours. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostOptionsSheet(
    post: Post,
    isFollowingAuthor: Boolean,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onToggleFollow: () -> Unit,
    onDelete: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        OptionRow(Icons.AutoMirrored.Outlined.Send, stringResource(R.string.share), onShare)
        if (post.isOwnPost) {
            OptionRow(
                icon = Icons.Outlined.Delete,
                label = stringResource(R.string.delete),
                onClick = onDelete,
                color = MaterialTheme.colorScheme.error,
            )
        } else {
            OptionRow(
                icon = if (isFollowingAuthor) Icons.Outlined.PersonRemove else Icons.Outlined.PersonAdd,
                label = if (isFollowingAuthor) {
                    stringResource(R.string.unfollow_user, post.username)
                } else {
                    stringResource(R.string.follow_user, post.username)
                },
                onClick = onToggleFollow,
            )
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

/** Asks before a post goes: there is no undo. */
@Composable
fun DeletePostDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_post_title)) },
        text = { Text(stringResource(R.string.delete_post_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun OptionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color = LocalContentColor.current,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(SpaceMedium),
    ) {
        Icon(icon, contentDescription = null, tint = color)
        Spacer(Modifier.width(SpaceMedium))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
    }
}

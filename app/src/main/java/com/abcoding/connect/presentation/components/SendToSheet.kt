package com.abcoding.connect.presentation.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeExtraSmall
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall

/**
 * "Send to": a post's Send button. Each person the user follows or chats with gets a
 * Send that drops the post into their conversation; "More apps" hands the post's text to
 * Android's share sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendToSheet(
    postId: String,
    onDismiss: () -> Unit,
    viewModel: SendToViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.send_to),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = SpaceSmall),
        )
        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
            items(viewModel.targets, key = { it.userId }) { person ->
                val sent = viewModel.hasSent(person.userId, postId)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpaceMedium, vertical = SpaceSmall),
                ) {
                    RemoteImage(
                        url = person.profilePictureUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(ProfilePictureSizeExtraSmall)
                            .clip(CircleShape),
                    )
                    Spacer(Modifier.width(SpaceMedium))
                    Text(
                        text = person.username,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (sent) {
                        OutlinedButton(onClick = {}, enabled = false) {
                            Text(stringResource(R.string.sent))
                        }
                    } else {
                        Button(onClick = { viewModel.send(person.userId, postId) }) {
                            Text(stringResource(R.string.send))
                        }
                    }
                }
            }
        }
        HorizontalDivider()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    viewModel.post(postId)?.let { shareOutside(context, it) }
                    onDismiss()
                }
                .padding(SpaceMedium)
                .navigationBarsPadding(),
        ) {
            Box(Modifier.size(ProfilePictureSizeExtraSmall), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Share, contentDescription = null)
            }
            Spacer(Modifier.width(SpaceMedium))
            Text(text = stringResource(R.string.more_apps), style = MaterialTheme.typography.titleSmall)
        }
    }
}

private const val PLAIN_TEXT = "text/plain"

/** Android's share sheet, with the post's author and caption as text. */
fun shareOutside(context: Context, post: Post) {
    val text = context.getString(R.string.share_post_text, post.username, post.description)
    val send = Intent(Intent.ACTION_SEND)
        .setType(PLAIN_TEXT)
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}

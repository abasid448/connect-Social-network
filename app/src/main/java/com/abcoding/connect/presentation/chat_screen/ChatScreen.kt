package com.abcoding.connect.presentation.chat_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Chat
import com.abcoding.connect.presentation.components.LocalBottomBarClearance
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeSmall
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.relativeTime

/** The inbox: one row per conversation, newest first. */
@Composable
fun ChatScreen(
    navController: NavController,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        StandardToolbar(
            navController = navController,
            title = {
                Text(text = stringResource(id = R.string.chat))
            },
            modifier = Modifier.fillMaxWidth(),
            showBackArrow = true,
        )
        if (viewModel.chats.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_messages_yet),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LocalBottomBarClearance.current),
        ) {
            items(viewModel.chats, key = { it.chatId }) { chat ->
                ChatRow(
                    chat = chat,
                    onClick = {
                        navController.navigate(Screen.MessageScreen.createRoute(chat.remoteUserId))
                    },
                )
            }
        }
    }
}

@Composable
private fun ChatRow(chat: Chat, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = SpaceMedium, vertical = SpaceSmall),
    ) {
        RemoteImage(
            url = chat.remoteUserProfilePictureUrl,
            contentDescription = null,
            modifier = Modifier
                .size(ProfilePictureSizeSmall)
                .clip(CircleShape),
        )
        Spacer(Modifier.width(SpaceMedium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chat.remoteUsername,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = chat.preview(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        chat.timestamp?.let {
            Spacer(Modifier.width(SpaceSmall))
            Text(
                text = relativeTime(it),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "You: …" for the user's own last message; a shared post has no text, so it says so. */
@Composable
private fun Chat.preview(): String = when {
    lastMessageIsPost && lastMessageIsOwn -> stringResource(R.string.you_sent_a_post)
    lastMessageIsPost -> stringResource(R.string.sent_a_post)
    lastMessageIsOwn -> stringResource(R.string.chat_you_prefix, lastMessage.orEmpty())
    else -> lastMessage.orEmpty()
}

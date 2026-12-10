package com.abcoding.connect.presentation.chat_screen

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ChatRepository
import com.abcoding.connect.domain.models.Chat
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    chatRepository: ChatRepository,
) : ViewModel() {

    /** Newest conversation first. */
    val chats: List<Chat> by derivedStateOf { chatRepository.chats() }
}

package com.abcoding.connect.presentation.message

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ChatRepository
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.domain.models.Message
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.Profile
import com.abcoding.connect.presentation.util.Constants
import com.abcoding.connect.presentation.util.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chatRepository: ChatRepository,
    private val profileRepository: ProfileRepository,
    private val postRepository: PostRepository,
) : ViewModel() {

    val remoteUserId: String = checkNotNull(savedStateHandle[Screen.ARG_USER_ID])

    val remote: Profile? by derivedStateOf { profileRepository.profile(remoteUserId) }

    /** Oldest first. */
    val messages: List<Message> by derivedStateOf { chatRepository.messages(remoteUserId) }

    val currentUserId: String get() = profileRepository.currentUserId

    var draft by mutableStateOf("")
        private set

    fun onDraftChange(text: String) {
        if (text.length <= Constants.MAX_MESSAGE_LENGTH) draft = text
    }

    fun send() {
        if (draft.isBlank()) return
        chatRepository.sendMessage(remoteUserId, draft)
        draft = ""
    }

    /** A post shared in the chat, or null if it has since been deleted. */
    fun post(postId: String): Post? = postRepository.post(postId)
}

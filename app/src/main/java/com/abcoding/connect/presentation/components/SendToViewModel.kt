package com.abcoding.connect.presentation.components

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ChatRepository
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.UserItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SendToViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val postRepository: PostRepository,
) : ViewModel() {

    val targets: List<UserItem> by derivedStateOf { chatRepository.shareTargets() }

    /** Read in composition, so a row turns to "Sent" the moment its message lands. */
    fun hasSent(userId: String, postId: String): Boolean = chatRepository.hasSentPost(userId, postId)

    fun send(userId: String, postId: String) {
        if (!hasSent(userId, postId)) chatRepository.sendPost(userId, postId)
    }

    fun post(postId: String): Post? = postRepository.post(postId)
}

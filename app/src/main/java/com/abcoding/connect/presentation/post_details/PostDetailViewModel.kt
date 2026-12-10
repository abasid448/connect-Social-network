package com.abcoding.connect.presentation.post_details

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.domain.models.Comment
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.util.Constants
import com.abcoding.connect.presentation.util.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val postRepository: PostRepository,
) : ViewModel() {

    private val postId: String = checkNotNull(savedStateHandle[Screen.ARG_POST_ID])

    /**
     * Opened from a comment icon, the comment field takes focus on arrival: true once, then
     * false. Written back to the handle so that coming back from a profile or the likes list
     * doesn't raise the keyboard again.
     */
    fun consumeFocusRequest(): Boolean {
        val pending: Boolean = savedStateHandle[Screen.ARG_FOCUS_COMMENT] ?: false
        savedStateHandle[Screen.ARG_FOCUS_COMMENT] = false
        return pending
    }

    /** Null once the post is gone — deleted, or a stale link in a chat. */
    val post: Post? by derivedStateOf { postRepository.post(postId) }
    val comments: List<Comment> by derivedStateOf { postRepository.comments(postId) }

    var draft by mutableStateOf("")
        private set

    fun onDraftChange(text: String) {
        if (text.length <= Constants.MAX_COMMENT_LENGTH) draft = text
    }

    fun toggleLike() {
        post?.let { postRepository.setLiked(it.id, !it.isLiked) }
    }

    fun toggleCommentLike(comment: Comment) =
        postRepository.setCommentLiked(comment.id, !comment.isLiked)

    fun sendComment() {
        if (draft.isBlank()) return
        postRepository.addComment(postId, draft)
        draft = ""
    }
}

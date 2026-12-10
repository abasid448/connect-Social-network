package com.abcoding.connect.presentation.post_details

import androidx.lifecycle.SavedStateHandle
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.testDatabase
import com.abcoding.connect.presentation.util.Screen
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PostDetailViewModelTest {

    private val posts = PostRepository(testDatabase())

    private fun viewModel(focusComment: Boolean) = PostDetailViewModel(
        SavedStateHandle(
            mapOf(
                Screen.ARG_POST_ID to posts.feed().first().id,
                Screen.ARG_FOCUS_COMMENT to focusComment,
            )
        ),
        posts,
    )

    @Test
    fun `the comment field is focused on arrival, not again on coming back`() {
        val viewModel = viewModel(focusComment = true)

        assertThat(viewModel.consumeFocusRequest()).isTrue()
        assertThat(viewModel.consumeFocusRequest()).isFalse()
    }

    @Test
    fun `opened from the post itself, the comment field waits`() {
        assertThat(viewModel(focusComment = false).consumeFocusRequest()).isFalse()
    }
}

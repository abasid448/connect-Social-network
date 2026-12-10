package com.abcoding.connect.presentation.create_post

import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.testDatabase
import com.abcoding.connect.presentation.util.states.StandardTextFieldState
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CreatePostViewModelTest {

    private val posts = PostRepository(testDatabase())
    private val viewModel = CreatePostViewModel(posts)

    @Test
    fun `there's no post without a photo`() {
        val before = posts.feed()
        viewModel.setDescriptionState(StandardTextFieldState(text = "Words only"))

        assertThat(viewModel.post()).isFalse()

        assertThat(viewModel.imageMissing).isTrue()
        assertThat(posts.feed()).isEqualTo(before)
    }

    @Test
    fun `a post with a photo leads the feed and clears the form`() {
        viewModel.setImage("content://picked/4")
        viewModel.setDescriptionState(StandardTextFieldState(text = "Fresh"))

        assertThat(viewModel.post()).isTrue()

        val first = posts.feed().first()
        assertThat(first.imageUrl).isEqualTo("content://picked/4")
        assertThat(first.description).isEqualTo("Fresh")
        assertThat(viewModel.imageUrl).isNull()
        assertThat(viewModel.descriptionState.value.text).isEmpty()
        assertThat(viewModel.imageMissing).isFalse()
    }
}

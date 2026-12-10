package com.abcoding.connect.presentation.create_post

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.presentation.util.states.StandardTextFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    private val postRepository: PostRepository,
) : ViewModel() {

    private val _descriptionState = mutableStateOf(StandardTextFieldState())
    val descriptionState: State<StandardTextFieldState> = _descriptionState

    /** The picked photo, or null until one is. */
    var imageUrl by mutableStateOf<String?>(null)
        private set

    /** Post was pressed without a photo: the image box says so. */
    var imageMissing by mutableStateOf(false)
        private set

    fun setDescriptionState(state: StandardTextFieldState) {
        _descriptionState.value = state
    }

    fun setImage(url: String) {
        imageUrl = url
        imageMissing = false
    }

    /** Posts and clears the form, or returns false when there's no photo yet. */
    fun post(): Boolean {
        val image = imageUrl
        if (image == null) {
            imageMissing = true
            return false
        }
        postRepository.createPost(image, _descriptionState.value.text)
        _descriptionState.value = StandardTextFieldState()
        imageUrl = null
        return true
    }
}

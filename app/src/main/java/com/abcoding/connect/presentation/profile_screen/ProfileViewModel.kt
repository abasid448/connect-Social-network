package com.abcoding.connect.presentation.profile_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.Profile
import com.abcoding.connect.presentation.util.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val profileRepository: ProfileRepository,
    private val postRepository: PostRepository,
) : ViewModel() {

    private val routeUserId: String? = savedStateHandle[Screen.ARG_USER_ID]

    /** Opened by route — someone's name, a list — rather than as the Profile tab: it has a back arrow. */
    val openedFromRoute: Boolean = routeUserId != null

    val userId: String = routeUserId ?: profileRepository.currentUserId

    val profile: Profile? by derivedStateOf { profileRepository.profile(userId) }
    val posts: List<Post> by derivedStateOf { postRepository.postsFor(userId) }

    private val _toolbarState = mutableStateOf(ProfileToolbarState())
    val toolbarState: State<ProfileToolbarState> = _toolbarState

    // These run on every scroll frame; the println that was here logged each one.
    fun setExpandedRatio(ratio: Float) {
        _toolbarState.value = _toolbarState.value.copy(expandedRatio = ratio)
    }

    fun setToolbarOffsetY(value: Float) {
        _toolbarState.value = _toolbarState.value.copy(toolbarOffsetY = value)
    }

    fun toggleFollow() {
        profile?.let { profileRepository.setFollowing(it.userId, !it.isFollowing) }
    }

    fun toggleLike(post: Post) = postRepository.setLiked(post.id, !post.isLiked)
}

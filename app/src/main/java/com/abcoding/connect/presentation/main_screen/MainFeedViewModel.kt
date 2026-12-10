package com.abcoding.connect.presentation.main_screen

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.data.ProfileRepository
import com.abcoding.connect.data.StoryRepository
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.UserStories
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainFeedViewModel @Inject constructor(
    private val postRepository: PostRepository,
    private val storyRepository: StoryRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    val posts: List<Post> by derivedStateOf { postRepository.feed() }

    /** The current user's own story first, then everyone with one. */
    val stories: List<UserStories> by derivedStateOf { storyRepository.stories() }

    val currentUserId: String get() = profileRepository.currentUserId

    fun toggleLike(post: Post) = postRepository.setLiked(post.id, !post.isLiked)

    fun toggleSave(post: Post) = postRepository.setSaved(post.id, !post.isSaved)

    fun isFollowing(userId: String): Boolean = profileRepository.profile(userId)?.isFollowing == true

    fun setFollowing(userId: String, follow: Boolean) = profileRepository.setFollowing(userId, follow)

    fun deletePost(postId: String) = postRepository.deletePost(postId)

    fun addStory(imageUrl: String) = storyRepository.addStory(imageUrl)
}

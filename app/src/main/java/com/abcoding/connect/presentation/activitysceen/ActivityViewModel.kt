package com.abcoding.connect.presentation.activitysceen

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.abcoding.connect.data.ActivityRepository
import com.abcoding.connect.data.PostRepository
import com.abcoding.connect.domain.models.Activity
import com.abcoding.connect.domain.models.util.ActivityType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Where tapping an activity goes. */
sealed interface ActivityTarget {
    data class Profile(val userId: String) : ActivityTarget
    data class Post(val postId: String) : ActivityTarget
    /** What it was about is gone. */
    data object None : ActivityTarget
}

@HiltViewModel
class ActivityViewModel @Inject constructor(
    activityRepository: ActivityRepository,
    private val postRepository: PostRepository,
) : ViewModel() {

    val activities: List<Activity> by derivedStateOf { activityRepository.activities() }

    /** A follow opens who followed; a like or comment opens the post it was on. */
    fun target(activity: Activity): ActivityTarget = when (activity.type) {
        ActivityType.FollowedUser -> ActivityTarget.Profile(activity.userId)
        ActivityType.LikedPost, ActivityType.CommentedOnPost -> postTarget(activity.parentId)
        ActivityType.LikedComment ->
            postRepository.postIdOfComment(activity.parentId)?.let(::postTarget) ?: ActivityTarget.None
    }

    private fun postTarget(postId: String): ActivityTarget =
        if (postRepository.post(postId) != null) ActivityTarget.Post(postId) else ActivityTarget.None
}

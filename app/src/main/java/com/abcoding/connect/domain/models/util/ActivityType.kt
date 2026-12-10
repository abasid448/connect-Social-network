package com.abcoding.connect.domain.models.util

/** The server's `ActivityType`, with the same wire values. */
enum class ActivityType(val type: Int) {
    LikedPost(0),
    LikedComment(1),
    CommentedOnPost(2),
    FollowedUser(3),
}

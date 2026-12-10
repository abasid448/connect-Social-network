package com.abcoding.connect.domain.models

/** One person in a list (search, followers, likes), as the server's `UserResponseItem`. */
data class UserItem(
    val userId: String,
    val username: String,
    val profilePictureUrl: String,
    val bio: String,
    val isFollowing: Boolean,
)

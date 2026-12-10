package com.abcoding.connect.domain.models

/** A post as the server's `PostResponse` returns it: author and counts already joined in. */
data class Post(
    val id: String,
    val userId: String,
    val username: String,
    val imageUrl: String,
    val profilePictureUrl: String,
    val description: String,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isOwnPost: Boolean,
    /** App-only: `PostResponse` has no timestamp, but the feed shows each post's age. */
    val timestamp: Long,
    /** App-only: the server has no saved posts. */
    val isSaved: Boolean,
)

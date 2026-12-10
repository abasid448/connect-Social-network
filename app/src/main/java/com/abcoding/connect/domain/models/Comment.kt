package com.abcoding.connect.domain.models

/** A comment as the server's `CommentResponse` returns it. */
data class Comment(
    val id: String,
    /** App-only: `CommentResponse` has no author id, which opening the author's profile needs. */
    val userId: String,
    val username: String,
    val profilePictureUrl: String,
    val timestamp: Long,
    val comment: String,
    val isLiked: Boolean,
    val likeCount: Int,
)

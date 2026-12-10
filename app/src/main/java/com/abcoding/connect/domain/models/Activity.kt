package com.abcoding.connect.domain.models

import com.abcoding.connect.domain.models.util.ActivityType

/**
 * Something another user did to you, as the server's `ActivityResponse`. [userId] and
 * [username] are who did it; [parentId] is the post, the comment or (for a follow) you.
 */
data class Activity(
    val id: String,
    val timestamp: Long,
    val userId: String,
    val parentId: String,
    val type: ActivityType,
    val username: String,
)

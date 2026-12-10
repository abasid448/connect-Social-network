package com.abcoding.connect.domain.models

/** App-only: the server has no stories. One photo in someone's story. */
data class StoryItem(
    val id: String,
    val imageUrl: String,
    val timestamp: Long,
    val isSeen: Boolean,
)

/** App-only: one person's story — their items, oldest first. */
data class UserStories(
    val userId: String,
    val username: String,
    val profilePictureUrl: String,
    val items: List<StoryItem>,
) {
    val hasUnseen: Boolean get() = items.any { !it.isSeen }
}

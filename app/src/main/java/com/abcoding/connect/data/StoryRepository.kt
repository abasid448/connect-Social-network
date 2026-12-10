package com.abcoding.connect.data

import com.abcoding.connect.domain.models.StoryItem
import com.abcoding.connect.domain.models.UserStories
import javax.inject.Inject
import javax.inject.Singleton

/** App-only: the server has no stories. */
@Singleton
class StoryRepository @Inject constructor(
    private val db: DemoDatabase,
) {
    /**
     * The current user first — even with nothing posted, since that's where adding one
     * starts — then everyone else who has a story, in a stable order.
     */
    fun stories(): List<UserStories> {
        val tables = db.tables
        val byUser = tables.stories.groupBy { it.userId }
        return tables.users
            .filter { it.id == db.currentUserId || it.id in byUser }
            .sortedBy { it.id != db.currentUserId }
            .map { user ->
                UserStories(
                    userId = user.id,
                    username = user.username,
                    profilePictureUrl = user.profilePictureUrl,
                    items = byUser[user.id].orEmpty()
                        .sortedBy { it.timestamp }
                        .map { StoryItem(it.id, it.imageUrl, it.timestamp, isSeen = it.id in tables.seenStoryIds) },
                )
            }
    }

    fun markSeen(storyId: String) {
        if (storyId in db.tables.seenStoryIds) return
        db.update { it.copy(seenStoryIds = it.seenStoryIds + storyId) }
    }

    fun addStory(imageUrl: String) {
        val row = StoryRow(db.newId(STORY_ID_PREFIX), db.currentUserId, imageUrl, db.now())
        db.update { it.copy(stories = it.stories + row) }
    }

    private companion object {
        const val STORY_ID_PREFIX = "s"
    }
}

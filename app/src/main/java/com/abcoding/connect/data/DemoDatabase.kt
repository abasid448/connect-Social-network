package com.abcoding.connect.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.abcoding.connect.domain.models.Message
import com.abcoding.connect.domain.models.UserItem
import com.abcoding.connect.domain.models.util.ActivityType
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

// The rows the in-memory store keeps. They mirror the server's Mongo documents; the
// repositories join them into the server's response shapes.

data class UserRow(
    val id: String,
    val username: String,
    val email: String,
    val bio: String,
    val profilePictureUrl: String,
    val bannerUrl: String?,
    /** Names from [DemoData.skills], at most [com.abcoding.connect.presentation.util.Constants.MAX_TOP_SKILLS]. */
    val skills: List<String>,
    val gitHubUrl: String?,
    val instagramUrl: String?,
    val linkedInUrl: String?,
)

data class PostRow(
    val id: String,
    val userId: String,
    val imageUrl: String,
    val description: String,
    val timestamp: Long,
)

data class CommentRow(
    val id: String,
    val postId: String,
    val userId: String,
    val comment: String,
    val timestamp: Long,
)

/** A like on a post or a comment: ids are unique across both. */
data class LikeRow(val userId: String, val parentId: String)

data class FollowRow(val followerId: String, val followedId: String)

/** App-only: the server has no stories. */
data class StoryRow(
    val id: String,
    val userId: String,
    val imageUrl: String,
    val timestamp: Long,
)

/** Something [byUserId] did to the current user. */
data class ActivityRow(
    val id: String,
    val timestamp: Long,
    val byUserId: String,
    val parentId: String,
    val type: ActivityType,
)

data class DemoTables(
    val users: List<UserRow>,
    val follows: Set<FollowRow>,
    /** Newest first. */
    val posts: List<PostRow>,
    val comments: List<CommentRow>,
    val likes: Set<LikeRow>,
    /** App-only: ids of the posts the current user saved. */
    val saved: Set<String>,
    val activities: List<ActivityRow>,
    val messages: List<Message>,
    val stories: List<StoryRow>,
    /** App-only: ids of the story items the current user has seen. */
    val seenStoryIds: Set<String>,
)

/**
 * Connect's data while it isn't connected to its server: every table, held in memory for
 * the life of the process.
 *
 * The tables are one Compose snapshot state, so anything that reads them while composing
 * — or inside a ViewModel's `derivedStateOf` — is redrawn when any write lands. One
 * object also makes each write atomic: deleting a post takes its comments and likes
 * with it in the same step.
 */
@Singleton
class DemoDatabase(
    initial: DemoTables,
    val currentUserId: String,
    private val clock: () -> Long,
) {
    @Inject
    constructor() : this(
        initial = DemoData.tables(now = System.currentTimeMillis()),
        currentUserId = DemoData.CURRENT_USER_ID,
        clock = System::currentTimeMillis,
    )

    var tables: DemoTables by mutableStateOf(initial)
        private set

    private val nextId = AtomicLong()

    fun update(transform: (DemoTables) -> DemoTables) {
        tables = transform(tables)
    }

    fun now(): Long = clock()

    fun newId(prefix: String): String = "$prefix-new-${nextId.incrementAndGet()}"
}

private const val CHAT_ID_SEPARATOR = ":"

/** One chat per pair of people, whichever of them wrote first. */
fun chatIdOf(userA: String, userB: String): String =
    listOf(userA, userB).sorted().joinToString(CHAT_ID_SEPARATOR)

/** A user as a row in a list, seen by the current user. */
internal fun DemoDatabase.userItem(row: UserRow): UserItem = UserItem(
    userId = row.id,
    username = row.username,
    profilePictureUrl = row.profilePictureUrl,
    bio = row.bio,
    isFollowing = FollowRow(currentUserId, row.id) in tables.follows,
)

/** Rows to list items, in a stable order: by username. */
internal fun DemoDatabase.userItems(ids: Collection<String>): List<UserItem> {
    val wanted = ids.toSet()
    return tables.users
        .filter { it.id in wanted }
        .sortedBy { it.username.lowercase() }
        .map { userItem(it) }
}

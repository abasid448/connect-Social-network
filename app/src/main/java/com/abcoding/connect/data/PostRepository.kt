package com.abcoding.connect.data

import com.abcoding.connect.domain.models.Comment
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.domain.models.UserItem
import javax.inject.Inject
import javax.inject.Singleton

/** The server's post, like and comment routes, answered from [DemoDatabase]. */
@Singleton
class PostRepository @Inject constructor(
    private val db: DemoDatabase,
) {
    /** As the server's feed: posts by the people the current user follows, plus their own. */
    fun feed(): List<Post> {
        val tables = db.tables
        val authors = tables.follows
            .filter { it.followerId == db.currentUserId }
            .map { it.followedId }
            .toSet() + db.currentUserId
        return tables.posts
            .filter { it.userId in authors }
            .sortedByDescending { it.timestamp }
            .mapNotNull { it.toPost(tables) }
    }

    fun postsFor(userId: String): List<Post> {
        val tables = db.tables
        return tables.posts
            .filter { it.userId == userId }
            .sortedByDescending { it.timestamp }
            .mapNotNull { it.toPost(tables) }
    }

    fun post(postId: String): Post? {
        val tables = db.tables
        return tables.posts.find { it.id == postId }?.toPost(tables)
    }

    /** Returns the new post's id. */
    fun createPost(imageUrl: String, description: String): String {
        val id = db.newId(POST_ID_PREFIX)
        val row = PostRow(id, db.currentUserId, imageUrl, description.trim(), db.now())
        db.update { it.copy(posts = listOf(row) + it.posts) }
        return id
    }

    /** Only the author can delete a post; its comments and every like on either go with it. */
    fun deletePost(postId: String) {
        db.update { tables ->
            val post = tables.posts.find { it.id == postId }
            if (post == null || post.userId != db.currentUserId) return@update tables
            val commentIds = tables.comments.filter { it.postId == postId }.map { it.id }.toSet()
            val gone = commentIds + postId
            tables.copy(
                posts = tables.posts - post,
                comments = tables.comments.filterNot { it.id in commentIds },
                likes = tables.likes.filterNot { it.parentId in gone }.toSet(),
                saved = tables.saved - postId,
                activities = tables.activities.filterNot { it.parentId in gone },
            )
        }
    }

    fun setLiked(postId: String, liked: Boolean) = setLike(postId, liked)

    fun setCommentLiked(commentId: String, liked: Boolean) = setLike(commentId, liked)

    /** App-only: the server has no saved posts. */
    fun setSaved(postId: String, saved: Boolean) {
        db.update { it.copy(saved = if (saved) it.saved + postId else it.saved - postId) }
    }

    fun likes(postId: String): List<UserItem> =
        db.userItems(db.tables.likes.filter { it.parentId == postId }.map { it.userId })

    /** Oldest first, as a conversation reads. */
    fun comments(postId: String): List<Comment> {
        val tables = db.tables
        return tables.comments
            .filter { it.postId == postId }
            .sortedBy { it.timestamp }
            .mapNotNull { row ->
                val author = tables.users.find { it.id == row.userId } ?: return@mapNotNull null
                Comment(
                    id = row.id,
                    userId = author.id,
                    username = author.username,
                    profilePictureUrl = author.profilePictureUrl,
                    timestamp = row.timestamp,
                    comment = row.comment,
                    isLiked = LikeRow(db.currentUserId, row.id) in tables.likes,
                    likeCount = tables.likes.count { it.parentId == row.id },
                )
            }
    }

    fun addComment(postId: String, text: String) {
        val comment = text.trim()
        if (comment.isEmpty()) return
        db.update { tables ->
            if (tables.posts.none { it.id == postId }) return@update tables
            val row = CommentRow(db.newId(COMMENT_ID_PREFIX), postId, db.currentUserId, comment, db.now())
            tables.copy(comments = tables.comments + row)
        }
    }

    fun postIdOfComment(commentId: String): String? =
        db.tables.comments.find { it.id == commentId }?.postId

    private fun setLike(parentId: String, liked: Boolean) {
        val row = LikeRow(db.currentUserId, parentId)
        db.update { it.copy(likes = if (liked) it.likes + row else it.likes - row) }
    }

    private fun PostRow.toPost(tables: DemoTables): Post? {
        val author = tables.users.find { it.id == userId } ?: return null
        return Post(
            id = id,
            userId = author.id,
            username = author.username,
            imageUrl = imageUrl,
            profilePictureUrl = author.profilePictureUrl,
            description = description,
            likeCount = tables.likes.count { it.parentId == id },
            commentCount = tables.comments.count { it.postId == id },
            isLiked = LikeRow(db.currentUserId, id) in tables.likes,
            isOwnPost = author.id == db.currentUserId,
            timestamp = timestamp,
            isSaved = id in tables.saved,
        )
    }

    private companion object {
        const val POST_ID_PREFIX = "p"
        const val COMMENT_ID_PREFIX = "c"
    }
}

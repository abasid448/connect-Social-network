package com.abcoding.connect.data

import com.abcoding.connect.domain.models.util.ActivityType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PostRepositoryTest {

    private val db = testDatabase()
    private val posts = PostRepository(db)
    private val profiles = ProfileRepository(db)

    private val someonesPost = "p-baz-ship"

    @Test
    fun `liking and unliking moves the count by one`() {
        val before = posts.post(someonesPost)!!
        assertThat(before.isLiked).isFalse()

        posts.setLiked(someonesPost, true)
        val liked = posts.post(someonesPost)!!
        assertThat(liked.isLiked).isTrue()
        assertThat(liked.likeCount).isEqualTo(before.likeCount + 1)

        posts.setLiked(someonesPost, false)
        assertThat(posts.post(someonesPost)).isEqualTo(before)
    }

    @Test
    fun `a comment is added last, by the current user, and counted`() {
        val before = posts.post(someonesPost)!!.commentCount

        posts.addComment(someonesPost, "  Nice one  ")

        assertThat(posts.post(someonesPost)!!.commentCount).isEqualTo(before + 1)
        val added = posts.comments(someonesPost).last()
        assertThat(added.comment).isEqualTo("Nice one")
        assertThat(added.userId).isEqualTo(ME)
        assertThat(added.timestamp).isEqualTo(NOW)
    }

    @Test
    fun `a blank comment is ignored`() {
        val before = posts.comments(someonesPost)
        posts.addComment(someonesPost, "   ")
        assertThat(posts.comments(someonesPost)).isEqualTo(before)
    }

    @Test
    fun `liking a comment toggles it`() {
        val comment = posts.comments(someonesPost).first()

        posts.setCommentLiked(comment.id, !comment.isLiked)

        val after = posts.comments(someonesPost).first()
        assertThat(after.isLiked).isEqualTo(!comment.isLiked)
        assertThat(after.likeCount).isEqualTo(comment.likeCount + if (comment.isLiked) -1 else 1)
    }

    @Test
    fun `a new post leads the feed and the author's profile`() {
        val id = posts.createPost("content://picked/1", " Fresh ")

        val first = posts.feed().first()
        assertThat(first.id).isEqualTo(id)
        assertThat(first.description).isEqualTo("Fresh")
        assertThat(first.isOwnPost).isTrue()
        assertThat(posts.postsFor(ME).first().id).isEqualTo(id)
    }

    @Test
    fun `deleting a post takes its comments and likes with it`() {
        val mine = posts.postsFor(ME).first { it.commentCount > 0 && it.likeCount > 0 }
        val commentIds = posts.comments(mine.id).map { it.id }.toSet()

        posts.deletePost(mine.id)

        assertThat(posts.post(mine.id)).isNull()
        assertThat(posts.feed().map { it.id }).doesNotContain(mine.id)
        assertThat(db.tables.comments.map { it.id }).containsNoneIn(commentIds)
        assertThat(db.tables.likes.map { it.parentId }).containsNoneIn(commentIds + mine.id)
    }

    @Test
    fun `someone else's post can't be deleted`() {
        posts.deletePost(someonesPost)
        assertThat(posts.post(someonesPost)).isNotNull()
    }

    @Test
    fun `the feed follows who the current user follows`() {
        val stranger = db.idOf("ui_design")
        assertThat(posts.feed().map { it.userId }).doesNotContain(stranger)

        profiles.setFollowing(stranger, true)
        assertThat(posts.feed().map { it.userId }).contains(stranger)

        profiles.setFollowing(stranger, false)
        assertThat(posts.feed().map { it.userId }).doesNotContain(stranger)
    }

    @Test
    fun `a liked comment resolves to its post`() {
        val likedComment = db.tables.activities.single { it.type == ActivityType.LikedComment }.parentId
        assertThat(posts.postIdOfComment(likedComment)).isEqualTo(someonesPost)
    }

    @Test
    fun `likes list exactly the people who liked`() {
        val likers = db.tables.likes.filter { it.parentId == someonesPost }.map { it.userId }
        assertThat(posts.likes(someonesPost).map { it.userId }).containsExactlyElementsIn(likers)
        assertThat(posts.post(someonesPost)!!.likeCount).isEqualTo(likers.size)
    }
}

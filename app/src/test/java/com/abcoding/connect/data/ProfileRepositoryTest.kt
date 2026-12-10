package com.abcoding.connect.data

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ProfileRepositoryTest {

    private val db = testDatabase()
    private val profiles = ProfileRepository(db)
    private val posts = PostRepository(db)

    @Test
    fun `following and unfollowing move both counts`() {
        val other = db.idOf("kotlin")
        val theirs = profiles.profile(other)!!
        val mine = profiles.profile(ME)!!
        assertThat(theirs.isFollowing).isFalse()

        profiles.setFollowing(other, true)
        assertThat(profiles.profile(other)!!.followerCount).isEqualTo(theirs.followerCount + 1)
        assertThat(profiles.profile(other)!!.isFollowing).isTrue()
        assertThat(profiles.profile(ME)!!.followingCount).isEqualTo(mine.followingCount + 1)

        profiles.setFollowing(other, false)
        assertThat(profiles.profile(other)).isEqualTo(theirs)
        assertThat(profiles.profile(ME)).isEqualTo(mine)
    }

    @Test
    fun `the current user can't follow themselves`() {
        val before = profiles.profile(ME)
        profiles.setFollowing(ME, true)
        assertThat(profiles.profile(ME)).isEqualTo(before)
    }

    @Test
    fun `search matches part of a username, ignoring case`() {
        assertThat(profiles.searchUsers("BAZ").map { it.username }).containsExactly("abdul_baz")
    }

    @Test
    fun `a blank search lists everyone but the current user`() {
        val everyone = profiles.searchUsers(" ").map { it.userId }
        assertThat(everyone).doesNotContain(ME)
        assertThat(everyone).hasSize(db.tables.users.size - 1)
    }

    @Test
    fun `an update changes the profile and the name on its posts`() {
        profiles.updateProfile(
            ProfileUpdate(
                username = " basid ",
                bio = "New bio",
                gitHubUrl = "https://github.com/x",
                instagramUrl = null,
                linkedInUrl = null,
                skills = listOf("Dart"),
                profilePictureUrl = "content://a",
                bannerUrl = null,
            )
        )

        val me = profiles.profile(ME)!!
        assertThat(me.username).isEqualTo("basid")
        assertThat(me.bio).isEqualTo("New bio")
        assertThat(me.gitHubUrl).isEqualTo("https://github.com/x")
        assertThat(me.topSkills.map { it.name }).containsExactly("Dart")
        assertThat(me.profilePictureUrl).isEqualTo("content://a")
        assertThat(posts.postsFor(ME).map { it.username }.toSet()).containsExactly("basid")
    }

    @Test
    fun `registering names the current user`() {
        profiles.register("  newname ", "a@b.co")
        assertThat(profiles.profile(ME)!!.username).isEqualTo("newname")
    }

    @Test
    fun `follower and following lists match the counts`() {
        val me = profiles.profile(ME)!!
        assertThat(profiles.followers(ME)).hasSize(me.followerCount)
        assertThat(profiles.following(ME)).hasSize(me.followingCount)
        assertThat(profiles.following(ME).all { it.isFollowing }).isTrue()
    }
}

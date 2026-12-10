package com.abcoding.connect.data

import com.abcoding.connect.domain.models.Profile
import com.abcoding.connect.domain.models.Skill
import com.abcoding.connect.domain.models.UserItem
import javax.inject.Inject
import javax.inject.Singleton

/** What Edit profile saves. Links are already normalised, or null when not set. */
data class ProfileUpdate(
    val username: String,
    val bio: String,
    val gitHubUrl: String?,
    val instagramUrl: String?,
    val linkedInUrl: String?,
    val skills: List<String>,
    val profilePictureUrl: String,
    val bannerUrl: String?,
)

/** The server's user, follow and skill routes, answered from [DemoDatabase]. */
@Singleton
class ProfileRepository @Inject constructor(
    private val db: DemoDatabase,
) {
    val currentUserId: String get() = db.currentUserId

    /** Every skill a profile can pick from, as the server's skill route lists them. */
    val skills: List<Skill> get() = DemoData.skills

    fun profile(userId: String): Profile? {
        val tables = db.tables
        val user = tables.users.find { it.id == userId } ?: return null
        return Profile(
            userId = user.id,
            username = user.username,
            bio = user.bio,
            followerCount = tables.follows.count { it.followedId == userId },
            followingCount = tables.follows.count { it.followerId == userId },
            postCount = tables.posts.count { it.userId == userId },
            profilePictureUrl = user.profilePictureUrl,
            bannerUrl = user.bannerUrl,
            topSkills = user.skills.mapNotNull { name -> skills.find { it.name == name } },
            gitHubUrl = user.gitHubUrl,
            instagramUrl = user.instagramUrl,
            linkedInUrl = user.linkedInUrl,
            isOwnProfile = userId == db.currentUserId,
            isFollowing = FollowRow(db.currentUserId, userId) in tables.follows,
        )
    }

    /** Everyone but the current user whose name contains [query]; a blank query lists them all. */
    fun searchUsers(query: String): List<UserItem> {
        val needle = query.trim()
        return db.userItems(
            db.tables.users
                .filter { it.id != db.currentUserId && it.username.contains(needle, ignoreCase = true) }
                .map { it.id }
        )
    }

    /** App-only: the server has no route listing followers. */
    fun followers(userId: String): List<UserItem> =
        db.userItems(db.tables.follows.filter { it.followedId == userId }.map { it.followerId })

    /** App-only: the server has no route listing who someone follows. */
    fun following(userId: String): List<UserItem> =
        db.userItems(db.tables.follows.filter { it.followerId == userId }.map { it.followedId })

    fun setFollowing(userId: String, follow: Boolean) {
        if (userId == db.currentUserId) return
        val row = FollowRow(db.currentUserId, userId)
        db.update { it.copy(follows = if (follow) it.follows + row else it.follows - row) }
    }

    fun updateProfile(update: ProfileUpdate) {
        updateCurrentUser {
            it.copy(
                username = update.username.trim(),
                bio = update.bio.trim(),
                gitHubUrl = update.gitHubUrl,
                instagramUrl = update.instagramUrl,
                linkedInUrl = update.linkedInUrl,
                skills = update.skills,
                profilePictureUrl = update.profilePictureUrl,
                bannerUrl = update.bannerUrl,
            )
        }
    }

    /** Signing up names the current user; there is no account to create without the server. */
    fun register(username: String, email: String) {
        updateCurrentUser { it.copy(username = username.trim(), email = email.trim()) }
    }

    private fun updateCurrentUser(transform: (UserRow) -> UserRow) {
        db.update { tables ->
            tables.copy(users = tables.users.map { if (it.id == db.currentUserId) transform(it) else it })
        }
    }
}

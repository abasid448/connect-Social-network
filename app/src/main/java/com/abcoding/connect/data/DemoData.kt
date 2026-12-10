package com.abcoding.connect.data

import androidx.annotation.DrawableRes
import com.abcoding.connect.BuildConfig
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Message
import com.abcoding.connect.domain.models.Skill
import com.abcoding.connect.domain.models.util.ActivityType

/**
 * Every literal of the demo world: the people, their posts, likes, comments, chats and
 * stories. The one place to change what a fresh install shows.
 *
 * Images are URLs, as the server sends them; bundled pictures use `android.resource`
 * URLs so one image loader serves these, picked photos and (later) the server alike.
 */
object DemoData {

    const val CURRENT_USER_ID = "u-me"

    private const val ABDUL_BAZ = "u-abdul-baz"
    private const val CONNECT_DEV = "u-connect-dev"
    private const val UX_VIBES = "u-ux-vibes"
    private const val UI_DESIGN = "u-ui-design"
    private const val DEV_LIFE = "u-dev-life"
    private const val KOTLIN = "u-kotlin"
    private const val MARTHA = "u-martha"

    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    fun drawableUrl(@DrawableRes id: Int): String = "android.resource://${BuildConfig.APPLICATION_ID}/$id"

    private const val SKILL_KOTLIN = "Kotlin"
    private const val SKILL_JAVASCRIPT = "JavaScript"
    private const val SKILL_CSHARP = "C#"

    /** What Edit profile offers. Only three have a bundled logo; the rest show their name. */
    val skills: List<Skill> = listOf(
        Skill(SKILL_KOTLIN, drawableUrl(R.drawable.ic_kotlin_logo)),
        Skill(SKILL_JAVASCRIPT, drawableUrl(R.drawable.ic_js_logo)),
        Skill("Assembly", ""),
        Skill("C++", ""),
        Skill("C", ""),
        Skill(SKILL_CSHARP, drawableUrl(R.drawable.ic_csharp_logo)),
        Skill("Dart", ""),
        Skill("TypeScript", ""),
        Skill("Python", ""),
    )

    fun tables(now: Long): DemoTables {
        val poster = drawableUrl(R.drawable.basid)
        val figures = drawableUrl(R.drawable.copy3)
        val trio = drawableUrl(R.drawable.copy4)
        val pair = drawableUrl(R.drawable.crop2)
        val connectLogo = drawableUrl(R.drawable.crop)
        val banner = drawableUrl(R.drawable.background)

        fun user(id: String, username: String, bio: String, avatar: String) = UserRow(
            id = id, username = username, email = "", bio = bio, profilePictureUrl = avatar,
            bannerUrl = null, skills = emptyList(), gitHubUrl = null, instagramUrl = null,
            linkedInUrl = null,
        )

        val users = listOf(
            UserRow(
                id = CURRENT_USER_ID,
                username = "Abdul Basid",
                email = "",
                bio = "Android developer, building Connect.",
                profilePictureUrl = poster,
                bannerUrl = banner,
                // The three the banner showed before skills could be chosen.
                skills = listOf(SKILL_JAVASCRIPT, SKILL_CSHARP, SKILL_KOTLIN),
                gitHubUrl = null,
                instagramUrl = null,
                linkedInUrl = null,
            ),
            user(ABDUL_BAZ, "abdul_baz", "Building in public. Shipping every week.", figures),
            user(CONNECT_DEV, "connect.dev", "News from the team behind Connect.", connectLogo),
            user(UX_VIBES, "ux.vibes", "Interfaces, type and dark mode.", trio),
            user(UI_DESIGN, "ui_design", "One UI study a day.", pair),
            user(DEV_LIFE, "dev.life", "Notes from a developer's day.", trio),
            user(KOTLIN, "kotlin", "All things Kotlin.", pair),
            user(MARTHA, "martha", "Designer. Coffee first.", figures),
        )

        val follows = setOf(
            FollowRow(CURRENT_USER_ID, ABDUL_BAZ),
            FollowRow(CURRENT_USER_ID, CONNECT_DEV),
            FollowRow(CURRENT_USER_ID, UX_VIBES),
            FollowRow(ABDUL_BAZ, CURRENT_USER_ID),
            FollowRow(CONNECT_DEV, CURRENT_USER_ID),
            FollowRow(UI_DESIGN, CURRENT_USER_ID),
            FollowRow(DEV_LIFE, CURRENT_USER_ID),
            FollowRow(MARTHA, CURRENT_USER_ID),
            FollowRow(ABDUL_BAZ, CONNECT_DEV),
            FollowRow(UX_VIBES, UI_DESIGN),
            FollowRow(MARTHA, UX_VIBES),
            FollowRow(KOTLIN, DEV_LIFE),
        )

        // The feed's three posts are the ones it showed before, with the same captions.
        val posts = listOf(
            PostRow("p-baz-ship", ABDUL_BAZ, poster, "Just shipped something massive 🚀 The grind never stops. Building in public, learning every single day — drop a ❤️ if you vibe!", now - 2 * HOUR),
            PostRow("p-connect-design", CONNECT_DEV, figures, "Design is how it works, not just how it looks. Minimal. Clean. Editorial. ✦", now - 4 * HOUR),
            PostRow("p-ux-dark", UX_VIBES, pair, "Dark mode supremacy. Keeping it edge-to-edge. 🌑", now - 6 * HOUR),
            PostRow("p-ui-study", UI_DESIGN, pair, "Study #112: a tab bar that's mostly glass.", now - 9 * HOUR),
            PostRow("p-me-tabbar", CURRENT_USER_ID, trio, "Working on the new tab bar.", now - 1 * DAY),
            PostRow("p-dev-desk", DEV_LIFE, trio, "Monday. Coffee, then code review.", now - 2 * DAY),
            PostRow("p-me-weekend", CURRENT_USER_ID, banner, "Weekend build session.", now - 3 * DAY),
            PostRow("p-kotlin-tip", KOTLIN, figures, "Tip: a sealed interface makes every `when` exhaustive.", now - 4 * DAY),
        )

        val comments = listOf(
            CommentRow("c-baz-1", "p-baz-ship", CONNECT_DEV, "Congrats, this looks great!", now - 90 * MINUTE),
            CommentRow("c-baz-2", "p-baz-ship", CURRENT_USER_ID, "Huge. Well done!", now - 80 * MINUTE),
            CommentRow("c-connect-1", "p-connect-design", UX_VIBES, "Editorial is the right word.", now - 3 * HOUR),
            CommentRow("c-me-1", "p-me-tabbar", ABDUL_BAZ, "That lens is wild.", now - 20 * HOUR),
            CommentRow("c-me-2", "p-me-tabbar", MARTHA, "Love how clean it is.", now - 18 * HOUR),
            CommentRow("c-weekend-1", "p-me-weekend", CONNECT_DEV, "Looking forward to it.", now - 2 * DAY),
        )

        val likes = setOf(
            LikeRow(CONNECT_DEV, "p-baz-ship"),
            LikeRow(UX_VIBES, "p-baz-ship"),
            LikeRow(MARTHA, "p-baz-ship"),
            LikeRow(ABDUL_BAZ, "p-connect-design"),
            LikeRow(UI_DESIGN, "p-connect-design"),
            LikeRow(MARTHA, "p-ux-dark"),
            LikeRow(ABDUL_BAZ, "p-me-tabbar"),
            LikeRow(MARTHA, "p-me-tabbar"),
            LikeRow(DEV_LIFE, "p-me-tabbar"),
            LikeRow(CONNECT_DEV, "p-me-weekend"),
            LikeRow(KOTLIN, "p-dev-desk"),
            LikeRow(ABDUL_BAZ, "c-baz-1"),
            LikeRow(UI_DESIGN, "c-baz-2"),
            LikeRow(CURRENT_USER_ID, "c-me-1"),
        )

        // What others did to the current user — each one matches a row above.
        val activities = listOf(
            ActivityRow("a-1", now - 20 * HOUR, ABDUL_BAZ, "p-me-tabbar", ActivityType.CommentedOnPost),
            ActivityRow("a-2", now - 19 * HOUR, ABDUL_BAZ, "p-me-tabbar", ActivityType.LikedPost),
            ActivityRow("a-3", now - 18 * HOUR, MARTHA, "p-me-tabbar", ActivityType.CommentedOnPost),
            ActivityRow("a-4", now - 17 * HOUR, MARTHA, "p-me-tabbar", ActivityType.LikedPost),
            ActivityRow("a-5", now - 16 * HOUR, DEV_LIFE, "p-me-tabbar", ActivityType.LikedPost),
            ActivityRow("a-6", now - 70 * MINUTE, UI_DESIGN, "c-baz-2", ActivityType.LikedComment),
            ActivityRow("a-7", now - 30 * HOUR, DEV_LIFE, CURRENT_USER_ID, ActivityType.FollowedUser),
            ActivityRow("a-8", now - 2 * DAY, CONNECT_DEV, "p-me-weekend", ActivityType.CommentedOnPost),
            ActivityRow("a-9", now - 2 * DAY - HOUR, CONNECT_DEV, "p-me-weekend", ActivityType.LikedPost),
            ActivityRow("a-10", now - 3 * DAY, MARTHA, CURRENT_USER_ID, ActivityType.FollowedUser),
        )

        fun chatId(a: String, b: String) = chatIdOf(a, b)
        val messages = listOf(
            Message("m-1", ABDUL_BAZ, CURRENT_USER_ID, "Did you see the new tab bar?", now - 2 * HOUR, chatId(ABDUL_BAZ, CURRENT_USER_ID)),
            Message("m-2", CURRENT_USER_ID, ABDUL_BAZ, "Yes! The lens is wild.", now - 110 * MINUTE, chatId(ABDUL_BAZ, CURRENT_USER_ID)),
            Message("m-3", ABDUL_BAZ, CURRENT_USER_ID, "Ship it 🚀", now - 1 * HOUR, chatId(ABDUL_BAZ, CURRENT_USER_ID)),
            Message("m-4", MARTHA, CURRENT_USER_ID, "", now - 5 * HOUR, chatId(MARTHA, CURRENT_USER_ID), sharedPostId = "p-connect-design"),
            Message("m-5", MARTHA, CURRENT_USER_ID, "This one's for you", now - 5 * HOUR + MINUTE, chatId(MARTHA, CURRENT_USER_ID)),
            Message("m-6", CURRENT_USER_ID, CONNECT_DEV, "Thanks for the follow!", now - 1 * DAY, chatId(CONNECT_DEV, CURRENT_USER_ID)),
        )

        val stories = listOf(
            StoryRow("s-baz-1", ABDUL_BAZ, figures, now - 3 * HOUR),
            StoryRow("s-baz-2", ABDUL_BAZ, poster, now - 50 * MINUTE),
            StoryRow("s-ui-1", UI_DESIGN, pair, now - 3 * HOUR),
            StoryRow("s-dev-1", DEV_LIFE, trio, now - 5 * HOUR),
            StoryRow("s-kotlin-1", KOTLIN, poster, now - 8 * HOUR),
        )

        return DemoTables(
            users = users,
            follows = follows,
            posts = posts,
            comments = comments,
            likes = likes,
            saved = emptySet(),
            activities = activities,
            messages = messages,
            stories = stories,
            seenStoryIds = setOf("s-dev-1"),
        )
    }
}

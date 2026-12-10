package com.abcoding.connect.presentation.util

import com.abcoding.connect.presentation.person_list.PersonListKind

sealed class Screen (val route : String){
    object SplashScreen : Screen("splash_screen")
    object LoginScreen: Screen("login_screen")
    object RegisterScreen : Screen("register_screen")
    object MainFeedScreen : Screen("main_feed_screen")
    object PostDetailScreen : Screen("post_detail_screen/{$ARG_POST_ID}?$ARG_FOCUS_COMMENT={$ARG_FOCUS_COMMENT}") {
        /** [focusComment] opens it with the comment field focused, as the comment icon does. */
        fun createRoute(postId: String, focusComment: Boolean = false) =
            "post_detail_screen/$postId?$ARG_FOCUS_COMMENT=$focusComment"
    }
    /** The inbox. */
    object ChatScreen : Screen("chat_screen")
    /** One conversation, with the person it's with. */
    object MessageScreen : Screen("message_screen/{$ARG_USER_ID}") {
        fun createRoute(userId: String) = "message_screen/$userId"
    }
    /** The Profile tab: always the current user. */
    object ProfileScreen : Screen("profile_screen")
    /** Anyone's profile, the current user's included, opened from somewhere in the app. */
    object UserProfileScreen : Screen("user_profile_screen/{$ARG_USER_ID}") {
        fun createRoute(userId: String) = "user_profile_screen/$userId"
    }
    object EditProfileScreen : Screen("edit_profile_screen")
    object SearchScreen : Screen("search_screen")
    /** Followers, following or a post's likes. */
    object PersonListScreen : Screen("person_list_screen/{$ARG_LIST_KIND}/{$ARG_SUBJECT_ID}") {
        fun createRoute(kind: PersonListKind, subjectId: String) = "person_list_screen/${kind.name}/$subjectId"
    }
    object CreatePostScreen : Screen("create_post_screen")
    object ActivityScreen : Screen("activity_screen c")
    /** The story viewer, starting at one person's story. */
    object StoryScreen : Screen("story_screen/{$ARG_USER_ID}") {
        fun createRoute(userId: String) = "story_screen/$userId"
    }

    companion object {
        const val ARG_POST_ID = "postId"
        const val ARG_FOCUS_COMMENT = "focusComment"
        const val ARG_USER_ID = "userId"
        const val ARG_LIST_KIND = "kind"
        const val ARG_SUBJECT_ID = "subjectId"
    }
}

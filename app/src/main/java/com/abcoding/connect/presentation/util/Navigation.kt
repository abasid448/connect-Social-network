package com.abcoding.connect.presentation.util

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abcoding.connect.presentation.activitysceen.ActivityScreen
import com.abcoding.connect.presentation.chat_screen.ChatScreen
import com.abcoding.connect.presentation.create_post.CreatePostScreen
import com.abcoding.connect.presentation.edit_profile.EditProfileScreen
import com.abcoding.connect.presentation.main_screen.MainFeedScreen
import com.abcoding.connect.presentation.message.MessageScreen
import com.abcoding.connect.presentation.person_list.PersonListScreen
import com.abcoding.connect.presentation.login.LoginScreen
import com.abcoding.connect.presentation.post_details.PostDetailScreen
import com.abcoding.connect.presentation.profile_screen.ProfileScreen
import com.abcoding.connect.presentation.register.RegisterScreen
import com.abcoding.connect.presentation.search.SearchScreen
import com.abcoding.connect.presentation.splash.SplashScreen
import com.abcoding.connect.presentation.story.StoryScreen

/** The destinations the bottom bar switches between. */
private val TabRoutes = setOf(
    Screen.MainFeedScreen.route,
    Screen.SearchScreen.route,
    Screen.CreatePostScreen.route,
    Screen.ProfileScreen.route,
)

private val NavBackStackEntry.isTab: Boolean
    get() = destination.route in TabRoutes

/**
 * Selects a bottom-bar tab the way a tab bar should: switching never stacks a new
 * entry on the last tab, and each tab gets its own state back when re-selected.
 *
 * Anchored on the home tab, not the graph's start destination: the graph starts at
 * Splash, which is gone from the stack by then. Logging in or registering clears
 * everything below the feed, so the home tab is the bottom of the stack.
 */
fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Screen.MainFeedScreen.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Tab to tab is instant, as on iOS — and the default crossfade would keep both
// screens composed and drawing for its whole 700ms. Null hands every other
// transition back to the NavHost default, so pushes and pops are unchanged.
private val tabEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? =
    { if (initialState.isTab) EnterTransition.None else null }

private val tabExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition? =
    { if (targetState.isTab) ExitTransition.None else null }

@Composable
fun Navigation(navController: NavHostController){
    NavHost(
        navController = navController,
        startDestination = Screen.SplashScreen.route,
        modifier = Modifier.fillMaxSize()
    ){
         composable(Screen.SplashScreen.route){
             SplashScreen(navController = navController )
         }
        composable(Screen.LoginScreen.route){
                LoginScreen(navController = navController)
         }
        composable(Screen.RegisterScreen.route){
            RegisterScreen(navController = navController)
        }
        composable(Screen.MainFeedScreen.route, enterTransition = tabEnter, exitTransition = tabExit){
            MainFeedScreen(navController = navController)
        }
        composable(Screen.ChatScreen.route){
            ChatScreen(navController = navController)
        }
        composable(
            Screen.MessageScreen.route,
            arguments = listOf(navArgument(Screen.ARG_USER_ID) { type = NavType.StringType }),
        ){
            MessageScreen(navController = navController)
        }
        composable(Screen.ActivityScreen.route){
            ActivityScreen(navController = navController)
        }
        composable(Screen.ProfileScreen.route, enterTransition = tabEnter, exitTransition = tabExit){
            ProfileScreen(navController = navController)
        }
        composable(
            Screen.UserProfileScreen.route,
            arguments = listOf(navArgument(Screen.ARG_USER_ID) { type = NavType.StringType }),
        ){
            ProfileScreen(navController = navController)
        }
        composable(Screen.EditProfileScreen.route){
            EditProfileScreen(navController = navController)
        }
        composable(Screen.CreatePostScreen.route, enterTransition = tabEnter, exitTransition = tabExit){
           CreatePostScreen(navController = navController)
        }
        composable(Screen.SearchScreen.route, enterTransition = tabEnter, exitTransition = tabExit){
            SearchScreen(navController = navController)
        }
        composable(
            Screen.PostDetailScreen.route,
            arguments = listOf(
                navArgument(Screen.ARG_POST_ID) { type = NavType.StringType },
                navArgument(Screen.ARG_FOCUS_COMMENT) {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ){
            PostDetailScreen(navController = navController)
        }
        composable(
            Screen.PersonListScreen.route,
            arguments = listOf(
                navArgument(Screen.ARG_LIST_KIND) { type = NavType.StringType },
                navArgument(Screen.ARG_SUBJECT_ID) { type = NavType.StringType },
            ),
        ){
            PersonListScreen(navController = navController)
        }
        composable(
            Screen.StoryScreen.route,
            arguments = listOf(navArgument(Screen.ARG_USER_ID) { type = NavType.StringType }),
        ){
            StoryScreen(navController = navController)
        }
    }
}

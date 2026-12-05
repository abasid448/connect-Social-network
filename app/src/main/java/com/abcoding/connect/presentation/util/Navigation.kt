package com.abcoding.connect.presentation.util

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abcoding.connect.domain.models.Post
import com.abcoding.connect.presentation.PersonListScreen
import com.abcoding.connect.presentation.activitysceen.ActivityScreen
import com.abcoding.connect.presentation.chat_screen.ChatScreen
import com.abcoding.connect.presentation.create_post.CreatePostScreen
import com.abcoding.connect.presentation.edit_profile.EditProfileScreen
import com.abcoding.connect.presentation.main_screen.MainFeedScreen
import com.abcoding.connect.presentation.login.LoginScreen
import com.abcoding.connect.presentation.post_details.PostDetailScreen
import com.abcoding.connect.presentation.profile_screen.ProfileScreen
import com.abcoding.connect.presentation.register.RegisterScreen
import com.abcoding.connect.presentation.search.SearchScreen
import com.abcoding.connect.presentation.splash.SplashScreen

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
 * Login, which stays at the bottom of the stack, so popping to it would drop the
 * user out of the app.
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

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun Navigation(navController: NavHostController){
    NavHost(
        navController = navController,
        startDestination = Screen.LoginScreen.route,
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
        composable(Screen.ActivityScreen.route){
            ActivityScreen(navController = navController)
        }
        composable(Screen.ProfileScreen.route, enterTransition = tabEnter, exitTransition = tabExit){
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

        composable(Screen.PostDetailScreen.route){
            PostDetailScreen(navController = navController,
                post = Post(
                    username = "Abdul Basid",
                    imageUrl = "",
                    profilePictureUrl = "",
                    description = "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed" +
                            " diam nonumy eirmod tempor invidunt ut labore et dolore \n  " +
                            "agna aliquyam erat, sed diam voluptuaLorem ipsum dolor sit amet, consetetur sadipscing elitr, sed \n " +
                            "diam nonumy eirmod tempor invidunt ut labore et dolore" +
                            "magna aliquyam erat, sed diam voluptua",
                    likeCount = 70,
                    commentCount = 17
                )
            )
        }
        composable(Screen.PersonalListScreen.route){
            PersonListScreen(navController = navController)
        }
    }
}
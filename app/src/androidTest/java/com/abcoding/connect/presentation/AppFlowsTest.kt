package com.abcoding.connect.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abcoding.connect.HiltTestActivity
import com.abcoding.connect.R
import com.abcoding.connect.data.DemoData
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.util.Navigation
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.TestTags
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The flows that were checked by hand on the device, run through the app's real
 * navigation graph and demo data. The bottom bar is left out: none of these use it.
 *
 * Every test shares one in-memory store (it lives as long as the process), so a test
 * that changes something other tests read — the follow below — puts it back.
 */
@RunWith(AndroidJUnit4::class)
class AppFlowsTest {

    @get:Rule
    val rule = createAndroidComposeRule<HiltTestActivity>()

    private lateinit var navController: NavHostController

    @Before
    fun setUp() {
        rule.setContent {
            navController = rememberNavController()
            ConnectTheme { Navigation(navController) }
        }
        // Splash plays first, then hands over to Login.
        rule.waitUntil(LAUNCH_TIMEOUT_MS) { route() == Screen.LoginScreen.route }
    }

    @Test
    fun emptyLoginStaysOnLoginAndFlagsBothFields() {
        rule.onNode(button(R.string.login)).performClick()

        rule.onAllNodesWithText(string(R.string.this_field_cant_be_empty)).assertCountEquals(2)
        assertThat(route()).isEqualTo(Screen.LoginScreen.route)
    }

    @Test
    fun loggingInLeavesNothingToGoBackTo() {
        logIn()

        assertThat(navController.previousBackStackEntry).isNull()
    }

    @Test
    fun registeringLeavesNothingToGoBackTo() {
        rule.onNodeWithText(string(R.string.dont_have_an_account_yet), substring = true).performClick()
        rule.waitUntil { route() == Screen.RegisterScreen.route }

        // Email, username, password: the order Register lays them out in.
        val fields = rule.onAllNodesWithTag(TestTags.STANDARD_TEXT_FIELD)
        fields[0].performTextInput(EMAIL)
        fields[1].performTextInput(USERNAME)
        fields[2].performTextInput(PASSWORD)
        rule.onNode(button(R.string.register)).performClick()

        rule.waitUntil { route() == Screen.MainFeedScreen.route }
        assertThat(navController.previousBackStackEntry).isNull()
    }

    @Test
    fun aStoryOpensFromTheFeedAndCloses() {
        logIn()
        val friend = DemoData.tables(now = 0L).let { tables ->
            tables.users.first { it.id == tables.stories.first().userId }.username
        }
        // Left running, the clock would play the whole story out and close it by itself.
        rule.mainClock.autoAdvance = false

        rule.onNodeWithContentDescription(string(R.string.story_of, friend)).performClick()
        rule.mainClock.advanceTimeBy(TRANSITION_MS)
        assertThat(route()).isEqualTo(Screen.StoryScreen.route)

        rule.onNodeWithContentDescription(string(R.string.close)).performClick()
        rule.mainClock.advanceTimeBy(TRANSITION_MS)
        assertThat(route()).isEqualTo(Screen.MainFeedScreen.route)
    }

    @Test
    fun theCommentIconOpensThePostAndACommentCanBePosted() {
        logIn()
        rule.onAllNodesWithContentDescription(string(R.string.comment)).onFirst().performClick()
        rule.waitUntil { route() == Screen.PostDetailScreen.route }

        rule.onNode(hasSetTextAction()).performTextInput(COMMENT)
        rule.onNode(button(R.string.post)).performClick()

        // Comments run oldest first, so the new one is at the end of the list.
        val posted = hasText(COMMENT) and !hasSetTextAction()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(posted)
        rule.onNode(posted).assertExists()
    }

    @Test
    fun sendingAPostToSomeoneMarksThemSent() {
        logIn()
        rule.onAllNodesWithContentDescription(string(R.string.share)).onFirst().performClick()
        rule.onNodeWithText(string(R.string.send_to)).assertExists()
        val sentBefore = rule.onAllNodesWithText(string(R.string.sent)).fetchSemanticsNodes().size

        rule.onAllNodes(button(R.string.send)).onFirst().performClick()

        rule.onAllNodesWithText(string(R.string.sent)).assertCountEquals(sentBefore + 1)
    }

    @Test
    fun followingFromAProfileToggles() {
        logIn()
        // The newest post in the demo feed is from someone the user already follows.
        rule.onAllNodesWithContentDescription(string(R.string.profile_image)).onFirst().performClick()
        rule.waitUntil { route() == Screen.UserProfileScreen.route }

        rule.onNode(button(R.string.unfollow)).performClick()
        rule.onNode(button(R.string.follow)).assertExists().performClick()
        rule.onNode(button(R.string.unfollow)).assertExists()
    }

    private fun logIn() {
        val fields = rule.onAllNodesWithTag(TestTags.STANDARD_TEXT_FIELD)
        fields[0].performTextInput(USERNAME)
        fields[1].performTextInput(PASSWORD)
        rule.onNode(button(R.string.login)).performClick()
        rule.waitUntil { route() == Screen.MainFeedScreen.route }
        // The route changes the moment Login navigates; the feed is drawn only once the
        // transition has run. A test that then stops the clock needs it drawn.
        rule.waitForIdle()
    }

    private fun route(): String? = navController.currentDestination?.route

    private fun string(@StringRes id: Int, vararg args: Any): String =
        rule.activity.getString(id, *args)

    /** A screen's title often shares its button's text; only the button is clickable. */
    private fun button(@StringRes id: Int): SemanticsMatcher = hasText(string(id)) and hasClickAction()

    private companion object {
        const val LAUNCH_TIMEOUT_MS = 10_000L
        const val TRANSITION_MS = 1_000L
        const val USERNAME = "tester"
        const val EMAIL = "tester@example.com"
        /** Meets Register's rules too: a capital and a digit. */
        const val PASSWORD = "Secret1"
        const val COMMENT = "Posted from the UI test"
    }
}

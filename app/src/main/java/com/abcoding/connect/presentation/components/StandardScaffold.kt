package com.abcoding.connect.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.BottomNavItem
import com.abcoding.connect.presentation.util.Screen
import com.abcoding.connect.presentation.util.navigateToTab
import com.abcoding.liquidglass.LiquidGlassTabBar
import com.abcoding.liquidglass.LiquidTab
import com.abcoding.liquidglass.LiquidTabBarStyle
import com.abcoding.liquidglass.liquidGlassSource
import com.abcoding.liquidglass.rememberLiquidGlassState
import com.abcoding.liquidglass.supportsGlassBackdrop

/**
 * How much room the bottom bar takes over the content: its height plus its gap off
 * the screen edge.
 *
 * The content draws *behind* the bar so the glass has something to show through it,
 * which means a scrolling list has to pad its end by this much or its last item can
 * never be scrolled out from under the bar.
 */
val LocalBottomBarClearance = compositionLocalOf { 0.dp }

/**
 * The library's defaults are its iOS measurements — side margins, glyph size. What
 * differs:
 *  - No ring around each glyph: inside it a Material icon draws at 62% of its size,
 *    while the stock iOS bar draws its symbols at full size.
 *  - Icons only. Without a row of captions the bar drops from 68dp to 62dp, and the
 *    pill keeps the 56dp height it had: a 3dp margin, so at rest it all but fills
 *    the bar, and held it stands ~7.5dp past it top and bottom.
 */
private val TabBarStyle = LiquidTabBarStyle(
    circledIcons = false,
    showLabels = false,
    height = 62.dp,
    pillInset = 3.dp,
)

/**
 * The least the bar floats off the screen edge. With gesture navigation iOS lets the
 * home indicator sit in this gap; a button-navigation inset is taller than this and
 * is cleared in full.
 */
private val MinBarBottomGap = 16.dp

@Composable
fun StandardScaffold(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    showBottomBar: Boolean = true,
    bottomNavItems: List<BottomNavItem> = defaultBottomNavItems(),
    content: @Composable () -> Unit,
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // A screen that shows the bar without being a tab (Chat) keeps the pill on the
    // tab the user came from, rather than snapping it to Home.
    val matchedIndex = bottomNavItems.indexOfFirst { it.route == currentRoute }
    var lastTabIndex by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(matchedIndex) {
        if (matchedIndex >= 0) lastTabIndex = matchedIndex
    }
    val selectedIndex = if (matchedIndex >= 0) matchedIndex else lastTabIndex

    val tabs = remember(bottomNavItems) {
        bottomNavItems.map { item ->
            LiquidTab(
                label = item.label,
                icon = item.icon,
                badge = item.alertCount,
                contentDescription = item.contentDescription ?: item.label,
            )
        }
    }

    // The content is recorded so the bar can show it through the glass: blurred and
    // bent by the rim lens from Android 10 up. Android 12+ does it with RenderEffect
    // and AGSL. Android 10–11 has neither, and the library fakes both with scaled
    // layers that replay the content once per lens band — on a Poco F1 that costs
    // ~16ms of RenderThread per scrolling frame against ~3.5ms for the flat fill
    // (debug build, measured 2026-12-07). Kept on there by choice, for the look.
    // The swell is gated separately and stays on everywhere: below API 33 it is a
    // resized capsule with no shader, and it is what makes the selection visibly grow
    // and travel between tabs.
    val glass = rememberLiquidGlassState()
    val useGlass = supportsGlassBackdrop


    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                LiquidGlassTabBar(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        val route = bottomNavItems[index].route
                        if (route != currentRoute) navController.navigateToTab(route)
                    },
                    glass = glass.takeIf { useGlass },
                    style = TabBarStyle,
                    enableTouchMorph = true,
                    modifier = Modifier.windowInsetsPadding(
                        WindowInsets.navigationBars.union(WindowInsets(bottom = MinBarBottomGap)),
                    ),
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        CompositionLocalProvider(
            LocalBottomBarClearance provides innerPadding.calculateBottomPadding(),
        ) {
            // No status-bar padding here: each screen draws its top edge — toolbar, header,
            // banner — up behind the status bar and pads only its own content, so the bar
            // is a continuation of the screen instead of a band of window colour above it.
            //
            // The background is painted again *after* the source modifier so the recording
            // holds it. The Scaffold's own fill sits underneath this Box, outside the
            // recording, which left the snapshot transparent between the feed's cards: the
            // held lens then bent nothing there, and the layered lens's per-channel passes
            // came apart into bands of pure blue and red.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (useGlass) Modifier.liquidGlassSource(glass) else Modifier)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun defaultBottomNavItems(): List<BottomNavItem> = listOf(
    BottomNavItem(
        route = Screen.MainFeedScreen.route,
        label = stringResource(R.string.home),
        icon = Icons.Outlined.Home,
    ),
    BottomNavItem(
        route = Screen.SearchScreen.route,
        label = stringResource(R.string.tab_search),
        icon = Icons.Outlined.Search,
    ),
    BottomNavItem(
        route = Screen.CreatePostScreen.route,
        label = stringResource(R.string.tab_create),
        icon = Icons.Outlined.AddBox,
        contentDescription = stringResource(R.string.make_post),
    ),
    BottomNavItem(
        route = Screen.ProfileScreen.route,
        label = stringResource(R.string.profile),
        icon = Icons.Outlined.Person,
    ),
)

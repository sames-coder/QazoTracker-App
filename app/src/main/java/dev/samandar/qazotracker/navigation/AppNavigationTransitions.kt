package dev.samandar.qazotracker.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset

/**
 * The app's navigation motion policy.
 *
 * A push moves the incoming screen from right to left. The previous screen only
 * shifts slightly, preserving depth without the heavy carousel effect. A pop is
 * the exact inverse: the detail exits to the right and its parent returns from
 * the left. The same policy is used by bottom-navigation destinations so every
 * route change feels consistent and preserves spatial direction.
 */
object AppNavigationTransitions {
    private val pushSlide = tween<IntOffset>(
        durationMillis = 320,
        easing = FastOutSlowInEasing,
    )
    private val pushFade = tween<Float>(
        durationMillis = 220,
        easing = FastOutSlowInEasing,
    )
    private val popSlide = tween<IntOffset>(
        durationMillis = 280,
        easing = FastOutSlowInEasing,
    )
    private val popFade = tween<Float>(
        durationMillis = 200,
        easing = FastOutSlowInEasing,
    )

    val pushEnter: EnterTransition =
        slideInHorizontally(
            animationSpec = pushSlide,
            initialOffsetX = { fullWidth -> fullWidth },
        ) + fadeIn(animationSpec = pushFade)

    val pushExit: ExitTransition =
        slideOutHorizontally(
            animationSpec = pushSlide,
            targetOffsetX = { fullWidth -> -fullWidth / 5 },
        ) + fadeOut(animationSpec = pushFade)

    val popEnter: EnterTransition =
        slideInHorizontally(
            animationSpec = popSlide,
            initialOffsetX = { fullWidth -> -fullWidth / 5 },
        ) + fadeIn(animationSpec = popFade)

    val popExit: ExitTransition =
        slideOutHorizontally(
            animationSpec = popSlide,
            targetOffsetX = { fullWidth -> fullWidth },
        ) + fadeOut(animationSpec = popFade)

    private val reverseTabEnter: EnterTransition =
        slideInHorizontally(
            animationSpec = pushSlide,
            initialOffsetX = { fullWidth -> -fullWidth },
        ) + fadeIn(animationSpec = pushFade)

    private val reverseTabExit: ExitTransition =
        slideOutHorizontally(
            animationSpec = pushSlide,
            targetOffsetX = { fullWidth -> fullWidth / 5 },
        ) + fadeOut(animationSpec = pushFade)

    /**
     * Bottom tabs follow their visual order. Moving right enters from the right;
     * moving left enters from the left. Non-tab routes keep the normal push.
     */
    fun tabEnter(fromRoute: String?, toRoute: String?): EnterTransition =
        if (isMovingToLowerTabIndex(fromRoute, toRoute)) reverseTabEnter else pushEnter

    fun tabExit(fromRoute: String?, toRoute: String?): ExitTransition =
        if (isMovingToLowerTabIndex(fromRoute, toRoute)) reverseTabExit else pushExit

    fun tabPopEnter(fromRoute: String?, toRoute: String?): EnterTransition =
        if (areBottomTabs(fromRoute, toRoute)) tabEnter(fromRoute, toRoute) else popEnter

    fun tabPopExit(fromRoute: String?, toRoute: String?): ExitTransition =
        if (areBottomTabs(fromRoute, toRoute)) tabExit(fromRoute, toRoute) else popExit

    private fun isMovingToLowerTabIndex(fromRoute: String?, toRoute: String?): Boolean {
        val fromIndex = bottomBarRouteIndex(fromRoute) ?: return false
        val toIndex = bottomBarRouteIndex(toRoute) ?: return false
        return toIndex < fromIndex
    }

    private fun areBottomTabs(fromRoute: String?, toRoute: String?): Boolean =
        bottomBarRouteIndex(fromRoute) != null && bottomBarRouteIndex(toRoute) != null
}

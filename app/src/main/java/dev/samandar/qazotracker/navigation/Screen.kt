package dev.samandar.qazotracker.navigation

import kotlinx.serialization.Serializable

/**
 * App-level typed navigation destinations.
 *
 * Route models live separately from graph composition so UI code can navigate
 * without depending on a particular [androidx.navigation.NavHost] setup.
 */
sealed interface Screen {
    @Serializable
    data object Onboarding : Screen

    @Serializable
    data object Dashboard : Screen

    @Serializable
    data object Stats : Screen

    @Serializable
    data object Calendar : Screen

    @Serializable
    data object Education : Screen

    @Serializable
    data object Profile : Screen

    @Serializable
    data object Notification : Screen

    @Serializable
    data object NamozVaqti : Screen

    @Serializable
    data class EducationDetail(val articleId: String) : Screen
}

private val bottomBarRouteIndices = mapOf(
    Screen.Dashboard::class.qualifiedName to 0,
    Screen.Stats::class.qualifiedName to 1,
    Screen.Calendar::class.qualifiedName to 2,
    Screen.Education::class.qualifiedName to 3,
)

/** True when [route] belongs to a peer destination in the bottom navigation. */
fun isBottomBarRoute(route: String?): Boolean = route in bottomBarRouteIndices

/** Visual order in the bottom bar: Home, Stats, Calendar, Education. */
fun bottomBarRouteIndex(route: String?): Int? = bottomBarRouteIndices[route]

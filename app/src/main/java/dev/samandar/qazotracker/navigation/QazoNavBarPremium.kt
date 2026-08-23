package dev.samandar.qazotracker.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.samandar.feature.dashboard.R

// ═══════════════════════════════════════════════════════════════════════════════
// CONSTANTS & MODELS
// ═══════════════════════════════════════════════════════════════════════════════

private object BottomBarDimens {
    val HEIGHT = 72.dp
    val CONTENT_HEIGHT = 64.dp
    val FAB_SIZE = 56.dp
    val NAV_ITEM_SIZE = 52.dp
    val ICON_SIZE = 24.dp
    val LABEL_SIZE = 10.sp
    val CORNER_RADIUS = 16.dp
    val HORIZONTAL_PADDING = 8.dp
    val VERTICAL_SPACING = 3.dp
}

private object BottomBarAnimSpecs {
    val ICON_SCALE: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val LABEL_FADE: AnimationSpec<Float> = tween(durationMillis = 200)

    val LABEL_WIDTH: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val FAB_SCALE: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    val TINT_CHANGE: AnimationSpec<Color> = tween(durationMillis = 200)
}

// ═══════════════════════════════════════════════════════════════════════════════
// MAIN COMPOSABLE
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Professional bottom navigation bar with centered FAB.
 *
 * ✨ Key Features:
 * - Smooth, optimal animations
 * - Centered floating action button
 * - Clean Material Design 3 styling
 * - Proper haptic feedback
 * - Efficient state management
 * - Works perfectly with gesture and 3-button navigation
 *
 * ✅ OPTIMAL: navigationBarsPadding() is BACK and CORRECT!
 * Why? We're not using edge-to-edge, so padding is safe and needed.
 * It ensures proper spacing above gesture/3-button navigation.
 */
@Composable
fun QazoBottomBarPremium(
    navController: NavHostController,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom bar on onboarding and other non-tabbed screens
    if (currentRoute == Screen.Onboarding::class.qualifiedName) return

    val items = rememberBottomNavItems()
    val isCurrentRouteInBottomBar = remember(currentRoute) {
        items.any { it.route::class.qualifiedName == currentRoute }
    }

    // Only show bar if current route is in bottom nav
    if (!isCurrentRouteInBottomBar) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // ✅ OPTIMAL: navigationBarsPadding() is BACK!
            // Now it's safe because we're not using edge-to-edge.
            // This ensures proper spacing for gesture/3-button navigation.
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        BottomBarDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BottomBarDimens.CONTENT_HEIGHT)
                .padding(horizontal = BottomBarDimens.HORIZONTAL_PADDING),
            horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left nav items
            items.take(2).forEach { item ->
                BottomNavItemView(
                    item = item,
                    isSelected = currentRoute == item.route::class.qualifiedName,
                    onClick = { navigateToRoute(navController, item.route) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Center FAB
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CenterFabButton(onClick = onFabClick)
            }

            // Right nav items
            items.takeLast(2).forEach { item ->
                BottomNavItemView(
                    item = item,
                    isSelected = currentRoute == item.route::class.qualifiedName,
                    onClick = { navigateToRoute(navController, item.route) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// COMPONENTS
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Subtle divider above the bottom bar
 */
@Composable
private fun BottomBarDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.12f)
            ),
    )
}

/**
 * Centered floating action button with optimal press animation
 */
@Composable
private fun CenterFabButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = BottomBarAnimSpecs.FAB_SCALE,
        label = "fabScale",
    )

    Box(
        modifier = modifier
            .size(BottomBarDimens.FAB_SIZE)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(BottomBarDimens.CORNER_RADIUS))
            .background(MaterialTheme.colorScheme.primary)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.sajda2),
            contentDescription = "Qazo namozlar",
            tint = Color.White,
            modifier = Modifier.size(BottomBarDimens.ICON_SIZE + 4.dp),
        )
    }
}

/**
 * Individual bottom navigation item with smooth animations
 *
 * Animates:
 * - Icon scale on selection
 * - Icon tint color
 * - Label opacity and width
 */
@Composable
private fun BottomNavItemView(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    // Icon scale animation: 1.0 → 1.15 when selected
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = BottomBarAnimSpecs.ICON_SCALE,
        label = "iconScale_${item.title}",
    )

    // Icon color animation: unselected gray → primary color
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
        },
        animationSpec = BottomBarAnimSpecs.TINT_CHANGE,
        label = "iconTint_${item.title}",
    )

    // Label opacity: 0 → 1 when selected
    val labelAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = BottomBarAnimSpecs.LABEL_FADE,
        label = "labelAlpha_${item.title}",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .size(
                width = BottomBarDimens.NAV_ITEM_SIZE,
                height = BottomBarDimens.CONTENT_HEIGHT,
            )
            .clip(RoundedCornerShape(BottomBarDimens.CORNER_RADIUS))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            )
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        // Icon with scale animation
        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.title,
            tint = iconTint,
            modifier = Modifier
                .size(BottomBarDimens.ICON_SIZE)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )

        // Subtle spacing
        Spacer(Modifier.height(BottomBarDimens.VERTICAL_SPACING))

        // Label with fade animation
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = BottomBarDimens.LABEL_SIZE,
            modifier = Modifier.graphicsLayer {
                alpha = labelAlpha
            },
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// HELPERS
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Memoized bottom nav items - build once, reuse across recompositions
 */
@Composable
private fun rememberBottomNavItems() = remember {
    listOf(
        BottomNavItem(
            Screen.Dashboard,
            "Home",
            dev.samandar.qazotracker.R.drawable.home2_ic,
        ),
        BottomNavItem(
            Screen.Stats,
            "Stats",
            dev.samandar.qazotracker.R.drawable.statis_ic,
        ),
        BottomNavItem(
            Screen.Calendar,
            "Calendar",
            dev.samandar.qazotracker.R.drawable.calendar_ic,
        ),
        BottomNavItem(
            Screen.Education,
            "Learn",
            dev.samandar.qazotracker.R.drawable.education2_ic,
        ),
    )
}

/**
 * Navigate with proper backstack management and animations
 */
private fun navigateToRoute(navController: NavHostController, route: Any) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// DATA MODELS
// ═══════════════════════════════════════════════════════════════════════════════

data class BottomNavItem(
    val route: Any,
    val title: String,
    val icon: Int,
)
package ir.kidzyland.story.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene

internal enum class NavigationDirection {
    Forward,
    Pop,
}

internal fun AnimatedContentTransitionScope<Scene<NavKey>>.navigationTransition(
    direction: NavigationDirection,
    layoutDirection: LayoutDirection,
): ContentTransform {
    val initialContentKey = initialState.entries.lastOrNull()?.contentKey
    val targetContentKey = targetState.entries.lastOrNull()?.contentKey
    return if (isTabKey(initialContentKey) && isTabKey(targetContentKey)) {
        fadeIn(tween(TAB_TRANSITION_DURATION_MILLIS)) togetherWith
            fadeOut(tween(TAB_TRANSITION_DURATION_MILLIS))
    } else {
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val slideSign = when (direction) {
            NavigationDirection.Forward -> if (isLtr) 1 else -1
            NavigationDirection.Pop -> if (isLtr) -1 else 1
        }
        horizontalSlideTransition(slideSign)
    }
}

internal fun AnimatedContentTransitionScope<Scene<NavKey>>.parallaxPredictivePopTransition(): ContentTransform {
    val initialContentKey = initialState.entries.lastOrNull()?.contentKey
    val targetContentKey = targetState.entries.lastOrNull()?.contentKey
    return if (isTabKey(initialContentKey) && isTabKey(targetContentKey)) {
        fadeIn(tween(TAB_TRANSITION_DURATION_MILLIS)) togetherWith
            fadeOut(tween(TAB_TRANSITION_DURATION_MILLIS))
    } else {
        val outgoingExit = slideOutHorizontally(
            targetOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
        )
        val incomingEnter = slideInHorizontally(
            initialOffsetX = { fullWidth -> (-fullWidth * 0.25f).toInt() },
            animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
        ) + fadeIn(
            initialAlpha = 0.85f,
            animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
        )
        (incomingEnter togetherWith outgoingExit).apply {
            targetContentZIndex = -1f
        }
    }
}

internal fun isTabKey(contentKey: Any?): Boolean {
    val key = contentKey?.toString() ?: return false
    return tabNames.any { name -> key == name || key.startsWith("$name:") }
}

private fun horizontalSlideTransition(direction: Int) =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth * direction },
        animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
    ) togetherWith
        slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth * direction },
            animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
        )

private val tabNames = listOf(HomeRoute.toString(), ProfileRoute.toString())
private const val NAV_TRANSITION_DURATION_MILLIS = 300
private const val TAB_TRANSITION_DURATION_MILLIS = 200

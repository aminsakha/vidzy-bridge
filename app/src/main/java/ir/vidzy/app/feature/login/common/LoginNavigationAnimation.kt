package ir.vidzy.app.feature.login.common

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import ir.vidzy.app.feature.login.phonenumber.ui.LoginDestination

private const val LOGIN_NAVIGATION_ANIMATION_DURATION = 300

internal fun loginNavigationTransitionSpec():
        AnimatedContentTransitionScope<LoginDestination>.() -> ContentTransform = {
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(LOGIN_NAVIGATION_ANIMATION_DURATION),
    ) + fadeIn(animationSpec = tween(LOGIN_NAVIGATION_ANIMATION_DURATION)) togetherWith
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(LOGIN_NAVIGATION_ANIMATION_DURATION),
            ) + fadeOut(animationSpec = tween(LOGIN_NAVIGATION_ANIMATION_DURATION)) using
            SizeTransform(clip = false)
}

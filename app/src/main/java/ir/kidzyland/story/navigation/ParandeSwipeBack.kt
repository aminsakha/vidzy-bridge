package ir.kidzyland.story.navigation

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventTransitionState
import kotlin.math.abs

internal fun isSwipeBackEligible(
    backStack: List<NavKey>,
): Boolean {
    if (backStack.size <= 1) return false
    val topKey = backStack.lastOrNull() ?: return false
    if (isTabKey(topKey) || isTabKey("$topKey:${topKey::class}")) return false
    if (topKey is InteractiveStoryWebRoute) return false
    return true
}

internal fun Modifier.interactiveSwipeBack(
    backStack: List<NavKey>,
    directInput: DirectNavigationEventInput,
    dispatcher: NavigationEventDispatcher?,
): Modifier = pointerInput(backStack, directInput, dispatcher) {
    val touchSlop = viewConfiguration.touchSlop

    awaitEachGesture {
        val down = awaitFirstDown(pass = PointerEventPass.Main, requireUnconsumed = false)
        val startPosition = down.position
        val velocityTracker = VelocityTracker()
        velocityTracker.addPointerInputChange(down)

        var isDragging = false
        var isLockedVertical = false
        var isLockedChild = false
        var lastProgress = -1f

        val screenWidth = size.width.toFloat()
        if (screenWidth <= 0f) return@awaitEachGesture
        val maxDragDistance = (screenWidth - touchSlop).coerceAtLeast(1f)

        while (true) {
            val pass = if (isDragging) PointerEventPass.Initial else PointerEventPass.Main
            val event = awaitPointerEvent(pass = pass)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break

            if (change.changedToUpIgnoreConsumed()) {
                velocityTracker.addPointerInputChange(change)
                if (isDragging) {
                    val velocity = velocityTracker.calculateVelocity()
                    val shouldComplete = when {
                        velocity.x > 800f -> true
                        velocity.x < -800f -> false
                        else -> lastProgress > 0.35f
                    }
                    if (shouldComplete) {
                        directInput.backCompleted()
                    } else {
                        directInput.backCancelled()
                    }
                    change.consume()
                }
                break
            }

            if (!change.pressed) {
                if (isDragging) {
                    directInput.backCancelled()
                }
                break
            }

            velocityTracker.addPointerInputChange(change)

            if (isLockedVertical || isLockedChild) {
                continue
            }

            // Must be eligible (internal pushed screen, not root tab or web)
            if (!isSwipeBackEligible(backStack)) {
                isLockedChild = true
                continue
            }

            val currentPosition = change.position
            val deltaX = currentPosition.x - startPosition.x
            val deltaY = currentPosition.y - startPosition.y

            if (!isDragging) {
                // Prioritize interactive child components when they consume the horizontal drag
                if (change.isConsumed) {
                    isLockedChild = true
                    continue
                }

                // Prioritize vertical scrolling
                if (abs(deltaY) > abs(deltaX) && abs(deltaY) > touchSlop) {
                    isLockedVertical = true
                    continue
                }

                // Ignore leftward drags
                if (deltaX < -touchSlop) {
                    isLockedChild = true
                    continue
                }

                // Confirm rightward horizontal back drag when dominant over vertical
                if (deltaX > touchSlop && abs(deltaX) > abs(deltaY) * 1.2f) {
                    if (dispatcher?.transitionState?.value is NavigationEventTransitionState.InProgress) {
                        isLockedChild = true
                        continue
                    }

                    isDragging = true
                    val dragDistance = (deltaX - touchSlop).coerceAtLeast(0f)
                    val progress = (dragDistance / maxDragDistance).coerceIn(0f, 1f)
                    lastProgress = progress
                    directInput.backStarted(
                        NavigationEvent(
                            swipeEdge = NavigationEvent.EDGE_LEFT,
                            progress = progress,
                            touchX = currentPosition.x,
                            touchY = currentPosition.y,
                        )
                    )
                    change.consume()
                }
            } else {
                val dragDistance = (deltaX - touchSlop).coerceAtLeast(0f)
                val progress = (dragDistance / maxDragDistance).coerceIn(0f, 1f)
                if (progress != lastProgress) {
                    lastProgress = progress
                    directInput.backProgressed(
                        NavigationEvent(
                            swipeEdge = NavigationEvent.EDGE_LEFT,
                            progress = progress,
                            touchX = currentPosition.x,
                            touchY = currentPosition.y,
                        )
                    )
                }
                change.consume()
            }
        }
    }
}

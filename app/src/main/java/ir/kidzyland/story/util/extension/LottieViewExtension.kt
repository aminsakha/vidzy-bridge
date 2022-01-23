package ir.kidzyland.story.util.extension

import com.airbnb.lottie.LottieAnimationView

fun LottieAnimationView.start() {
    if (isVisible() && isAnimating)
        return

    playAnimation()
    show()
}

fun LottieAnimationView.stop() {
    gone()
    pauseAnimation()
}

fun LottieAnimationView.changeState(isLoading: Boolean) {
    if (isLoading) {
        start()
    } else {
        stop()
    }
}
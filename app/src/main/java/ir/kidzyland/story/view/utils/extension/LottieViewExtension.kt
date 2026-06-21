package ir.kidzyland.story.view.utils.extension

import com.airbnb.lottie.LottieAnimationView

fun LottieAnimationView.start() {
    playAnimation()
    show()
}

fun LottieAnimationView.stop() {
    pauseAnimation()
    hide()
}

fun LottieAnimationView.changeState(isLoading: Boolean) {
    if (isLoading) {
        start()
    } else {
        stop()
    }
}

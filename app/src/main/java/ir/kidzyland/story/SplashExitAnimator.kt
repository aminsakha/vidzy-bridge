package ir.kidzyland.story

import android.animation.AnimatorSet
import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreenViewProvider

internal class SplashExitAnimator {
    private var animator: AnimatorSet? = null

    fun animate(splash: SplashScreenViewProvider, skipAnimation: Boolean) {
        cancel()
        if (skipAnimation || !animationsEnabled(splash.view.context)) {
            splash.remove()
            return
        }
        val scaleKeyframes = arrayOf(
            Keyframe.ofFloat(0f, 1f),
            Keyframe.ofFloat(0.4f, 1.07f).apply {
                interpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
            },
            Keyframe.ofFloat(1f, 1f).apply { interpolator = OvershootInterpolator(1.4f) },
        )
        val entranceAnimator = ObjectAnimator.ofPropertyValuesHolder(
            splash.iconView,
            PropertyValuesHolder.ofKeyframe(View.SCALE_X, *scaleKeyframes),
            PropertyValuesHolder.ofKeyframe(View.SCALE_Y, *scaleKeyframes),
            PropertyValuesHolder.ofKeyframe(
                View.ROTATION,
                Keyframe.ofFloat(0f, 0f),
                Keyframe.ofFloat(0.4f, -4f).apply {
                    interpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
                },
                Keyframe.ofFloat(1f, 0f).apply { interpolator = OvershootInterpolator(1.4f) },
            ),
        ).apply {
            duration = 200L
            interpolator = LinearInterpolator()
        }
        val exitBounce = AnimatorSet().apply {
            playSequentially(
                ObjectAnimator.ofPropertyValuesHolder(
                    splash.iconView,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 0.92f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 0.92f),
                    PropertyValuesHolder.ofFloat(View.ROTATION, 0f, -4f),
                ).apply {
                    duration = 60L
                    interpolator = PathInterpolator(0.4f, 0f, 1f, 1f)
                },
                ObjectAnimator.ofPropertyValuesHolder(
                    splash.iconView,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 0.92f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.92f, 1f),
                    PropertyValuesHolder.ofFloat(View.ROTATION, -4f, 0f),
                ).apply {
                    duration = 260L
                    interpolator = OvershootInterpolator(3f)
                },
            )
        }
        val exitAnimator = AnimatorSet().apply {
            playTogether(
                exitBounce,
                ObjectAnimator.ofFloat(splash.view, View.ALPHA, 1f, 0f).apply {
                    duration = 320L
                    interpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
                },
            )
        }
        val splashAnimator = AnimatorSet().apply {
            // Animate immediately, then run the existing 320ms exit without changing its timing.
            playSequentially(entranceAnimator, exitAnimator)
            // Animator.cancel() also dispatches onEnd; remove the splash exactly once.
            doOnEnd {
                it.removeAllListeners()
                splash.remove()
                animator = null
            }
        }
        animator = splashAnimator
        splashAnimator.start()
    }

    fun cancel() {
        animator?.cancel()
    }

    private fun animationsEnabled(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ValueAnimator.areAnimatorsEnabled()
        } else {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }
}

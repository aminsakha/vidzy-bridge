package ir.kidzyland.story.util

import java.util.concurrent.TimeUnit

fun calculateTimeDifference(startTime: Long, endTime: Long): Int {

    val durationMillis = kotlin.math.abs(endTime - startTime)
    val durationSecs = TimeUnit.MILLISECONDS.toSeconds(durationMillis)

    return durationSecs.toInt()
}
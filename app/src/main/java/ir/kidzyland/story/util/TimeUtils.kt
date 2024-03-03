package ir.kidzyland.story.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

fun calculateTimeDifference(startTime: Long, endTime: Long): Int {

    val durationMillis = kotlin.math.abs(endTime - startTime)
    val durationSecs = TimeUnit.MILLISECONDS.toSeconds(durationMillis)

    return durationSecs.toInt()
}

fun getCurrentTime(): String {
    val millis = System.currentTimeMillis()
    val date = Date(millis)
    val sdf = SimpleDateFormat("HH:mm")
    return sdf.format(date)
}

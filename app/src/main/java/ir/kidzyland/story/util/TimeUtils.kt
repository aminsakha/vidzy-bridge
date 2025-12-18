package ir.kidzyland.story.util

import android.os.Build
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

const val START_DAY_SECONDS = 28800 // 08:00 morning
const val END_DAY_SECONDS = 72000 // 08:00 night

fun calculateTimeDifference(startTime: Long, endTime: Long): Int {
    val durationMillis = kotlin.math.abs(endTime - startTime)
    val durationSecs = TimeUnit.MILLISECONDS.toSeconds(durationMillis)

    return durationSecs.toInt()
}

fun calculateSpendTime(startTime: Long) = calculateTimeDifference(
    startTime = startTime,
    System.currentTimeMillis()
)

fun getCurrentTime(): String {
    val millis = System.currentTimeMillis()
    val date = Date(millis)
    val sdf = SimpleDateFormat("HH:mm")
    return sdf.format(date)
}

fun getDaySeconds(timeString: String): Int {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val time = LocalTime.parse(timeString)
        return time.hour * 60 * 60 + time.minute * 60
    } else {
        val parts = timeString.split(":")
        val hours = parts[0].toInt()
        val minutes = parts[1].toInt()
        return hours * 60 * 60 + minutes * 60
    }
}

fun getDayTimeInSeconds(currentTimeMillis: Long): Int {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = currentTimeMillis
    }
    val hours = calendar.get(Calendar.HOUR_OF_DAY)
    val minutes = calendar.get(Calendar.MINUTE)
    val seconds = calendar.get(Calendar.SECOND)

    return (hours * 3600 + minutes * 60 + seconds)
}

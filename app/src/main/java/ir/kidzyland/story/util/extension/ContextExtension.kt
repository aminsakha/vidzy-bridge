package ir.kidzyland.story.util.extension

import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.CalendarTool
import ir.kidzyland.story.view.widget.Toaster
import java.text.SimpleDateFormat
import java.util.*

fun Context.message(@StringRes message: Int, duration: Int = Toast.LENGTH_SHORT) {
    Toaster.message(this, message, duration)
}

fun Context.message(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toaster.message(this, message, duration)
}

fun Context.error(@StringRes message: Int, duration: Int = Toast.LENGTH_LONG) {
    Toaster.error(this, message, duration)
}

fun Context.error(message: String, duration: Int = Toast.LENGTH_LONG) {
    Toaster.error(this, message, duration)
}

fun Context.providerPath(): String = BuildConfig.APPLICATION_ID + ".provider"


/**
 * Time Utils
 **/


fun Context.relativeDate(timeStamp: Long): String {
    val now = System.currentTimeMillis()
    val differ = now - timeStamp
    return if (differ < 60 * 1000) {//less than one minute
        getString(R.string.right_now)
    } else if (differ < 60 * 60 * 1000) { //less than one hour
        getString(R.string.some_minutes_ago, (differ / (60 * 1000)).toString())
    } else if (differ < 24 * 60 * 60 * 1000) {//less than one day
        getString(R.string.some_hours_ago, (differ / (60 * 60 * 1000)).toString())
    } else if (differ < 2 * 24 * 60 * 60 * 1000) {//yesterday
        getString(R.string.yesterday)
    } else if (differ < 4 * 24 * 60 * 60 * 1000 && differ > 3 * 24 * 60 * 60 * 1000) {//2 days ago and 3 days ago
        getString(R.string.some_days_ago, (differ / (24 * 60 * 60 * 1000)).toString())
    } else {
        getDateString(timeStamp)
    }
}

private fun getDateString(timeStamp: Long): String {
    val date = Date(timeStamp)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US) // the format of your date
    sdf.timeZone = TimeZone.getTimeZone("GMT+4:30") // give a timezone reference for formating (see comment at the bottom
    val formattedDate = sdf.format(date)
    val cal = CalendarTool(Integer.valueOf(formattedDate.substring(0, 4)), Integer.valueOf(formattedDate.substring(5, 7)), Integer.valueOf(formattedDate.substring(8, 10)))
    return cal.iranianDate
}

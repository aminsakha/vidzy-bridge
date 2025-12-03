package ir.kidzyland.story.view.utils.extension

import android.app.Activity
import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.DisplayMetrics
import android.widget.Toast
import androidx.annotation.StringRes
import ir.kidzy.logger.Logger
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.CalendarTool
import ir.kidzyland.story.view.widget.Toaster
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
 * View Utils
 ***/

enum class DeviceSize { TABLET, PHONE, PHONE_SMALL }

fun Activity.getDeviceSizeCategory(): DeviceSize {
    val dm = DisplayMetrics()
    this.windowManager.defaultDisplay.getMetrics(dm)
    val scaleDensity = dm.scaledDensity
    val x = Math.pow((dm.widthPixels / dm.xdpi).toDouble(), 2.0)
    val y = Math.pow((dm.heightPixels / dm.ydpi).toDouble(), 2.0)
    val displayinInch = Math.sqrt(x + y)

    return if (displayinInch > 6.3)
        DeviceSize.TABLET
    else if (displayinInch > 4.9 && scaleDensity > 2)
        DeviceSize.PHONE
    else if (displayinInch > 4.0 && scaleDensity > 1.5)
        DeviceSize.PHONE
    else
        DeviceSize.PHONE_SMALL
}

fun Activity.isTablet(): Boolean = this.getDeviceSizeCategory() == DeviceSize.TABLET

fun Activity.isSmallPhone(): Boolean = this.getDeviceSizeCategory() == DeviceSize.PHONE_SMALL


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
    sdf.timeZone =
        TimeZone.getTimeZone("GMT+4:30") // give a timezone reference for formating (see comment at the bottom
    val formattedDate = sdf.format(date)
    val cal = CalendarTool(
        Integer.valueOf(formattedDate.substring(0, 4)),
        Integer.valueOf(formattedDate.substring(5, 7)),
        Integer.valueOf(formattedDate.substring(8, 10))
    )
    return cal.iranianDate
}


fun Context.getDeviceRamSize(): Long {
    val actManager: ActivityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo: ActivityManager.MemoryInfo = ActivityManager.MemoryInfo()
    actManager.getMemoryInfo(memInfo)
    return (memInfo.totalMem / (1024 * 1024))
}


fun Context.dpToPx(dp: Int): Int {
    val density = this.resources.displayMetrics.density
    return (dp * density).toInt()
}

/**
 * Files Utils
 ***/

fun Context.saveFile(
    resultArrays: ByteArray,
    file: File,
): Boolean {
    return try {
        if (!file.exists()) {
            file.createNewFile()
            Logger.d("DOWNLOAD", "file write is created ! ")
        }
        val fos = FileOutputStream(file)
        fos.write(resultArrays)
        Logger.d("DOWNLOAD", "file write is written  ! ")
        fos.close()
        true

    } catch (e: Exception) {
        Logger.d("DOWNLOAD", "file write Exception is :  ${e.message}")
        false
    }
}


/**
 * foreground service
 */

fun Context.startDownloadService(intent: Intent) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}

fun Context.isMyServiceRunning(serviceClass: Class<out Service>) = try {
    (getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
        .getRunningServices(Int.MAX_VALUE)
        .any { it.service.className == serviceClass.name }
} catch (e: Exception) {
    false
}

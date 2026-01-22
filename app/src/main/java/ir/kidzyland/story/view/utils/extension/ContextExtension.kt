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
import ir.kidzyland.story.view.widget.Toaster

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

enum class DeviceSize { TABLET, PHONE, PHONE_SMALL }

fun Activity.getDeviceSizeCategory(): DeviceSize {
    val displayMetrics = resources.displayMetrics

    val (widthPixels, heightPixels) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            // Fallback for older devices
            @Suppress("DEPRECATION")
            DisplayMetrics().also { windowManager.defaultDisplay.getRealMetrics(it) }
                .let { it.widthPixels to it.heightPixels }
        }

    // Physical diagonal size (inches)
    val widthInches = widthPixels / displayMetrics.xdpi
    val heightInches = heightPixels / displayMetrics.ydpi
    val diagonalInches = kotlin.math.sqrt(
        (widthInches * widthInches) + (heightInches * heightInches)
    )

    return when {
        diagonalInches >= 8.0 -> DeviceSize.TABLET
        diagonalInches >= 5.0 -> DeviceSize.PHONE
        else -> DeviceSize.PHONE_SMALL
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

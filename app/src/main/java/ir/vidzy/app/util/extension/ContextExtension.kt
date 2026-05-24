package ir.vidzy.app.util.extension

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.DisplayMetrics
import android.widget.Toast
import androidx.annotation.StringRes
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.model.ReviewErrorCode
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.CalendarTool
import ir.vidzy.app.view.widget.Toaster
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

/** Screen Orientation */

/*fun Context.isTablet(context: Context): Boolean {
    return ((context.resources.configuration.screenLayout
            and Configuration.SCREENLAYOUT_SIZE_MASK)
            >= Configuration.SCREENLAYOUT_SIZE_LARGE)
}*/

/*fun Context.orientationInitialization(): Int {
    return if (isTablet(this)) {
        ProductInfo.SCREEN_ORIENTATION_LANDSCAPE
    } else {
        ProductInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}*/

/** VPN */
fun Context.vpnIsConnected(): Boolean {
    val connectivityManager =
        this.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val vpnInUse =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork: Network? = connectivityManager.activeNetwork
            val caps: NetworkCapabilities? =
                connectivityManager.getNetworkCapabilities(activeNetwork)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) ?: kotlin.run { false }
        } else {
            connectivityManager.activeNetworkInfo?.type == ConnectivityManager.TYPE_VPN
        }

    return vpnInUse
}

/**
 * View Utils
 * *
 */
enum class DeviceSize {
    TABLET,
    PHONE,
    PHONE_SMALL,
}

fun Activity.getDeviceSizeCategory(): DeviceSize {
    val dm = DisplayMetrics()
    this.windowManager.defaultDisplay.getMetrics(dm)
    val scaleDensity = dm.scaledDensity
    val x = Math.pow((dm.widthPixels / dm.xdpi).toDouble(), 2.0)
    val y = Math.pow((dm.heightPixels / dm.ydpi).toDouble(), 2.0)
    val displayinInch = Math.sqrt(x + y)

    return if (displayinInch > 6.3) DeviceSize.TABLET
    else if (displayinInch > 4.9 && scaleDensity > 2) DeviceSize.PHONE
    else if (displayinInch > 4.0 && scaleDensity > 1.5) DeviceSize.PHONE else DeviceSize.PHONE_SMALL
}

enum class UserDeviceType {
    TV,
    TABLET,
    PHONE,
}

fun Activity.getUserDeviceType(): UserDeviceType {
    val configuration = resources.configuration
    val screenWidthDp = configuration.screenWidthDp
    return when {
        screenWidthDp < 600 -> UserDeviceType.PHONE
        screenWidthDp in 600..699 -> UserDeviceType.TABLET
        else -> {
            UserDeviceType.TV
        }
    }
}

fun Activity.isLandscapeDevice(): Boolean = isTVDevice()

fun Activity.isPhoneDevice(): Boolean = this.getUserDeviceType() == UserDeviceType.PHONE

fun Activity.isTVDevice(): Boolean = BuildConfig.FLAVOR == "tv"

fun Activity.isTabletDevice(): Boolean = this.getUserDeviceType() == UserDeviceType.TABLET

/** Time Utils */
fun Context.relativeDate(timeStamp: Long): String {
    val now = System.currentTimeMillis()
    val differ = now - timeStamp
    return if (differ < 60 * 1000) { // less than one minute
        getString(R.string.right_now)
    } else if (differ < 60 * 60 * 1000) { // less than one hour
        getString(R.string.some_minutes_ago, (differ / (60 * 1000)).toString())
    } else if (differ < 24 * 60 * 60 * 1000) { // less than one day
        getString(R.string.some_hours_ago, (differ / (60 * 60 * 1000)).toString())
    } else if (differ < 2 * 24 * 60 * 60 * 1000) { // yesterday
        getString(R.string.yesterday)
    } else if (
        differ < 4 * 24 * 60 * 60 * 1000 && differ > 3 * 24 * 60 * 60 * 1000
    ) { // 2 days ago and 3 days ago
        getString(R.string.some_days_ago, (differ / (24 * 60 * 60 * 1000)).toString())
    } else {
        getDateString(timeStamp)
    }
}

fun Context.relativeDateSubscription(timeStamp: Long): String {
    var answer = ""
    var time = timeStamp

    if (timeStamp > 24 * 60 * 60 * 30) {
        val month = time / (24 * 60 * 60 * 30)
        answer += getString(R.string.some_month_later, (month).toString())
        time -= month * (24 * 60 * 60 * 30)
    }
    if (timeStamp > 24 * 60 * 60) {
        val day = time / (60 * 60 * 24)
        answer += getString(R.string.some_days_later, (day).toString())
        time -= day * (24 * 60 * 60)
    }
    if (timeStamp > 60 * 60) {
        val hour = time / (60 * 60)
        answer += getString(R.string.some_hours_later, (hour).toString())
        time -= hour * (60 * 60)
    }
    return answer
}

private fun getDateString(timeStamp: Long): String {
    val date = Date(timeStamp)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US) // the format of your date
    sdf.timeZone =
        TimeZone.getTimeZone(
            "GMT+4:30"
        ) // give a timezone reference for formating (see comment at the bottom
    val formattedDate = sdf.format(date)
    val cal =
        CalendarTool(
            Integer.valueOf(formattedDate.substring(0, 4)),
            Integer.valueOf(formattedDate.substring(5, 7)),
            Integer.valueOf(formattedDate.substring(8, 10)),
        )
    return cal.iranianDate
}

/** File Utils */
fun Context.getFilesDirFilesPath(): String? {
    return this.filesDir.path
}

fun Context.deleteFile(fileName: String) {
    try {
        val path = getFilesDirFilesPath()
        val file = File("${path}/${fileName}")
        val deleted: Boolean = file.delete()
        if (!deleted) {
            val deleted2: Boolean = file.getCanonicalFile().delete()
            if (!deleted2) {
                val deleted3: Boolean = this.deleteFile(file.getName())
            }
        }
    } catch (e: Exception) {
        Logger.e("${e.message}")
    }
}

fun Context.writeBytesToFile(fileOutput: String, bytes: ByteArray) {
    val saltOutFile = FileOutputStream(fileOutput, true)
    saltOutFile.write(bytes)
    saltOutFile.close()
}

fun Context.saveFile(videoHash: String, resultArrays: ByteArray) {
    val file = File("${getFilesDirFilesPath()}/${videoHash}")
    Logger.d("vidzyDownload", "file write pass is :   ${getFilesDirFilesPath()} ")

    if (!file.exists()) {
        file.createNewFile()
        Logger.d("vidzyDownload", "file write is created ! ")
    }

    writeBytesToFile("${getFilesDirFilesPath()}/${videoHash}", resultArrays)
    Logger.d("vidzyDownload", "file write is written  ! ")
}

fun Context.getDownloadedBytes(videoHash: String): Long {
    return try {
        val file = File("${getFilesDirFilesPath()}/$videoHash")
        file.length()
    } catch (e: java.lang.Exception) {
        0
    }
}

/** call */
fun Context.callToNumber(phone: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
        this.startActivity(intent)
    } catch (e: Exception) {
        Logger.d(e.stackTraceToString())
    }
}

/** Rate */
fun Context.giveMarketRate() {
    try {
        when (BuildConfig.FLAVOR) {
            "myket" -> {
                startActivity(
                    Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("myket://comment?id=${BuildConfig.APPLICATION_ID}")
                    }
                )
            }

            "bazaar" -> {
                startActivity(
                    Intent(Intent.ACTION_EDIT).apply {
                        data = Uri.parse("bazaar://details?id=${BuildConfig.APPLICATION_ID}")
                        setPackage(BuildConfig.BAZAAR_PACKAGE)
                    }
                )
            }

            "playstore" -> {
                val manager = ReviewManagerFactory.create(this)
                manager.requestReviewFlow().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val result = task.result
                        val flow = manager.launchReviewFlow(this as Activity, result)
                        flow.addOnCompleteListener {}
                    } else {
                        @ReviewErrorCode
                        val reviewErrorCode = (task.exception as ReviewException).errorCode
                    }
                }
            }
        }
    } catch (e: Exception) {}
}

/** foreground service */
fun Context.startDownloadService(intent: Intent) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}

/** Check Package */
fun Context.isPackageInstalled(packageName: String): Boolean {
    return try {
        packageManager.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

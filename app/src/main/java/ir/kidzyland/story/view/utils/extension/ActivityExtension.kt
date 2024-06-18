package ir.kidzyland.story.view.utils.extension

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import ir.kidzy.logger.Logger
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.view.fragment.BaseFragment
import java.net.NetworkInterface
import java.util.Collections


/**
 * App Flavors
 */
const val isBazaarVersion = BuildConfig.FLAVOR == "bazaar"
const val isPodBoxVersion = BuildConfig.FLAVOR == "podbox"
const val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
const val isDirectVersion = BuildConfig.FLAVOR == "direct"


/**
 * Show fragment in a container
 */
fun FragmentActivity.showFragment(
    fragment: BaseFragment,
    @IdRes containerViewId: Int,
    hasAnim: Boolean = true
) {
    val tag = fragment.fragmentTag() + System.currentTimeMillis().toString()
    val fragmentTransition = supportFragmentManager.beginTransaction()
    //in & out transitions
    if (hasAnim)
        fragmentTransition.setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
    fragmentTransition.replace(
        containerViewId,
        fragment,
        tag
    )
    fragmentTransition.commit()
}


/**
 * Share a text with or without image
 */
fun Activity.sharePost(@StringRes textRes: Int, imageUri: Uri? = null) {
    sharePost(getString(textRes), imageUri)
}

fun Activity.sharePost(text: String, imageUri: Uri? = null) {
    val sendIntent = Intent(Intent.ACTION_SEND)
    imageUri?.let {
        // sharing image
        sendIntent.type = "image/*"
        sendIntent.putExtra(Intent.EXTRA_TEXT, text)
        sendIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
    } ?: kotlin.run {
        // share text
        sendIntent.type = "text/plain"
        sendIntent.putExtra(Intent.EXTRA_TEXT, text)
    }

    sendIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    startActivity(Intent.createChooser(sendIntent, getString(R.string.share_menu_title)))
}

/**
 * Market staff
 */

fun Activity.openAppPageInMarket(directLink: String = "", podBoxLink: String = "") {
    try {
        when {
            isPodBoxVersion -> {
                openUrlInBrowser(podBoxLink)
            }
            isDirectVersion -> {
                openUrlInBrowser(directLink)
            }
            else -> openUrlInBrowser(BuildConfig.MARKET_PAGE)
        }
    } catch (e: ActivityNotFoundException) {
        val marketUrl = when {
            isBazaarVersion -> {
                "http://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}"
            }
            else -> {
                "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
            }
        }
        openUrlInBrowser(marketUrl)
    }
}

fun Activity.openUrlInBrowser(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    startActivity(intent)
}

fun Activity.openUrlInChromeTab(url: String) {
    val builder = CustomTabsIntent.Builder()
    builder.setUrlBarHidingEnabled(false)
    builder.setToolbarColor(ContextCompat.getColor(this, R.color.primary_color))
    val customTabsIntent = builder.build()
    customTabsIntent.launchUrl(this, Uri.parse(url))
}

/**
 * Show / hide keyboard
 */

fun Activity.showKeyboard(view: View) {
    val inputMethodManager: InputMethodManager =
        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.showSoftInput(view, 0)
}

fun Activity.hideKeyboard(view: View) {
    val inputMethodManager: InputMethodManager =
        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

/**
 * Avatars Grid size
 **/

fun Activity.getAvatarGridSize(): Int {
    return when (getDeviceSizeCategory()) {
        DeviceSize.TABLET -> 5
        DeviceSize.PHONE_SMALL -> 3
        else -> 4
    }
}

fun Activity.getListsGridSize(): Int {
    return when (getDeviceSizeCategory()) {
        DeviceSize.TABLET -> 5
        DeviceSize.PHONE_SMALL -> 3
        else -> 4
    }
}

fun Activity.getCatGridSize(): Int {
    return when (getDeviceSizeCategory()) {
        DeviceSize.TABLET -> 6
        DeviceSize.PHONE_SMALL -> 4
        else -> 5
    }
}

/**
 * Screen on / off
 **/

fun Activity.keepScreenOn() {
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
}

fun Activity.disableKeepScreenOn() {
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
}

fun Activity.isVpnActive(): Boolean {
//    if (BuildConfig.DEBUG)
//        return false

    var iface = ""
    try {
        for (networkInterface in Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (networkInterface.isUp) iface = networkInterface.name
            Logger.d("IFACE NAME: $iface")

            if (iface.contains("tun") || iface.contains("ppp") || iface.contains("pptp")) {
                return true
            }
        }
    } catch (e1: Exception) {
        e1.printStackTrace()
    }
    return false
}



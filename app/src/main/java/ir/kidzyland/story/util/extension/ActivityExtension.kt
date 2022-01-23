package ir.kidzyland.story.util.extension

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.DisplayMetrics
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.fragment.app.FragmentActivity
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.view.fragment.BaseFragment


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
    hasAnim: Boolean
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


fun Activity.openWhatsAppSupport(number: String) {
    val url = "https://api.whatsapp.com/send?phone=$number"
    val intent = Intent(Intent.ACTION_VIEW)
    intent.data = Uri.parse(url)
    this.startActivity(intent)
}

fun Activity.openUrlInBrowser(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    startActivity(intent)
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
 * View Utils
 ***/

enum class DeviceSize { TABLET, LARGE, MEDIUM, SMALL }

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
        DeviceSize.LARGE
    else if (displayinInch > 4.0 && scaleDensity > 1.5)
        DeviceSize.MEDIUM
    else
        DeviceSize.SMALL
}

fun Activity.isTablet(): Boolean = this.getDeviceSizeCategory() == DeviceSize.TABLET

fun Activity.isSmallPhone(): Boolean = this.getDeviceSizeCategory() == DeviceSize.SMALL

fun Activity.getSmallestWidth() =
    resources.configuration.smallestScreenWidthDp

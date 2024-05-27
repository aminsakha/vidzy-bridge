package ir.vidzy.app.util.extension

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.view.activity.SettingActivity
import ir.vidzy.app.view.activity.SettingActivity.Companion.SETTING_TYPE_WITH_PASS
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


/**
 * App Flavors
 */
const val isBazaarVersion = BuildConfig.FLAVOR == "bazaar"
const val isPodBoxVersion = BuildConfig.FLAVOR == "podbox"
const val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
const val isDirectVersion = BuildConfig.FLAVOR == "direct"

const val RQ_SPEECH_REC = 102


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

    val fm = supportFragmentManager.findFragmentById(containerViewId)
    fm?.let {
        fragmentTransition.remove(it)
    }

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
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    } catch (e: Exception) {
        Toaster.message(this, R.string.need_to_install_browser, Toast.LENGTH_LONG)
        CoroutineScope(Dispatchers.IO).launch {
            delay(1000)
            openAppPageInMarket()
        }
    }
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

fun Activity.hideKeyboard(view: View?) {
    val inputMethodManager: InputMethodManager =
        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(view?.windowToken, 0)
}

fun Activity.askSpeechInput() {
    if (!SpeechRecognizer.isRecognitionAvailable(this)) {
        Toaster.message(this, "تشخیص صدا فعال نیست")
    } else {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        i.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE, "fa"
        )
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "اسم ویدیو رو بگو")

        startActivityForResult(i, RQ_SPEECH_REC)
    }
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
        DeviceSize.TABLET -> 4
        DeviceSize.PHONE_SMALL -> 2
        else -> 3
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

fun Activity.initializeUsageTimerLocker(
    renewalView: View,
    exitView: View,
    onRenewalClick: () -> Unit,
    onExitClick: () -> Unit
) {

    renewalView.setTvFocusableChange()
    renewalView.setVidzyClickListener {
        onRenewalClick()
        SettingActivity.showSettingActivity(this, SETTING_TYPE_WITH_PASS)
    }

    exitView.setTvFocusableChange()
    exitView.setVidzyClickListener {
        onExitClick()
        finishAffinity()
    }

}
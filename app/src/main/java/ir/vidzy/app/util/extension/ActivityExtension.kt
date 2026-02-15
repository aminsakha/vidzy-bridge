package ir.vidzy.app.util.extension

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.TypedValue
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.view.activity.ChallengeActivity
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SerialActivity
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster


/**
 * App Flavors
 */
const val isBazaarVersion = BuildConfig.FLAVOR == "bazaar"
const val isPodBoxVersion = BuildConfig.FLAVOR == "podbox"
const val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
const val isDirectVersion = BuildConfig.FLAVOR == "direct"

const val RQ_SPEECH_REC = 102

const val ACTION_BUY_SUBSCRIPTION = "subscription"
private const val ACTION_OPEN_FILM = "films"
private const val ACTION_OPEN_SEASON = "episodes"
private const val ACTION_OPEN_SERIAL = "seasons"
private const val ACTION_EDIT_PROFILE = "profile"
private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"
private const val ACTION_OPEN_TAG_DATA = "tag-data"
private const val ACTION_OPEN_CHALLENGE = "challenges"

private const val REDIRECT_URL_KEY = "redirectUrl"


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


fun FragmentActivity.switchFragment(
    fragment: Fragment,
    @IdRes containerViewId: Int,
    hasAnim: Boolean = true,
    tag: String = fragment::class.java.simpleName
) {
    val transaction = supportFragmentManager.beginTransaction()

    if (hasAnim) {
        transaction.setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
    }

    // Hide all fragments in the container
    supportFragmentManager.fragments.forEach { f ->
        if (f.isAdded && f.id == containerViewId) {
            transaction.setMaxLifecycle(f, Lifecycle.State.STARTED)
            transaction.hide(f)
        }
    }

    // Show or add the target fragment
    val existingFragment = supportFragmentManager.findFragmentByTag(tag)
    if (existingFragment == null) {
        transaction.add(containerViewId, fragment, tag)
    } else {
        transaction.show(existingFragment)
        transaction.setMaxLifecycle(existingFragment, Lifecycle.State.RESUMED)
    }

    transaction.commit()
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
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        startActivity(intent)
    } catch (e: Exception) {
        Logger.e(exception = e)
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
        Toaster.message(this, getString(R.string.voice_detection_not_active))
    } else {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        i.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE, "fa-IR"
        )
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_detection_video_name))

        startActivityForResult(i, RQ_SPEECH_REC)
    }
}

/**
 * soft key
 */

fun Activity.closeSoftKey() {
    this.currentFocus?.let { view ->
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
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
    exitView: View,
    onExitClick: () -> Unit
) {
    exitView.setVidzyClickListener {
        onExitClick()
        finishAffinity()
    }
}

/**
 * deep link
 */

fun Activity.handleDeepLink(
    link: String,
    dataUri: Uri? = null,
    onBuyingSubscription: (uri: Uri) -> Unit,
    onShowChallengeList: () -> Unit = {}
) {
    when {
        link.contains(ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
            var subscriptionId: Long? = null
            dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
                ?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                } ?: dataUri?.lastPathSegment?.let {
                try {
                    subscriptionId = it.toLong()
                } catch (e: NumberFormatException) {
                    Logger.e(e)
                }
            }

            SubscriptionActivity.showSubscription(
                this,
                redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                selectedSubscriptionId = subscriptionId
            )
        }

        link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
            dataUri?.let { onBuyingSubscription(it) }
        }

        link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
            dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
                ?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                try {
                    SingleVideoActivity.showVideo(this, it.toLong())
                } catch (e: NumberFormatException) {
                    finish()
                }
            }
        }

        link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
            dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
                ?.let {
                    try {
                        GridVideoListActivity.showSeasonActivity(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                try {
                    GridVideoListActivity.showSeasonActivity(this, seasonId = it.toLong())
                } catch (e: NumberFormatException) {
                    finish()
                }
            }
        }

        link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
            dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
                ?.let {
                    try {
                        SerialActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                try {
                    SerialActivity.showSerial(this, serialId = it.toLong())
                } catch (e: NumberFormatException) {
                    finish()
                }
            }
        }

        link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
            MainActivity.showProfilePage(this)
        }

        link.contains(ACTION_OPEN_TAG_DATA, ignoreCase = true) -> {
            val redirectUrl = dataUri?.getQueryParameter(REDIRECT_URL_KEY) ?: dataUri?.path
            val tagId = redirectUrl
                ?.substringAfterLast('/')
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            val tags = tagId?.let { listOf(it) } ?: emptyList()

            if (tags.isEmpty()) {
                finish()
            } else {
                GridVideoListActivity.showTagDataActivity(this, tags)
            }
        }

        link.contains(ACTION_OPEN_CHALLENGE, ignoreCase = true) -> {
            val entityId = dataUri
                ?.getQueryParameter(REDIRECT_URL_KEY)
                ?.substringAfterLast('/')
                ?.toLongOrNull()
                ?: dataUri?.lastPathSegment?.toLongOrNull()

            if (entityId != null) {
                ChallengeActivity.showChallengeDetail(this, entityId = entityId)
            } else {
                onShowChallengeList()
            }
        }
    }
}


/**
 * px
 */


fun Activity.dpToPx(dp: Float): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        this.resources.displayMetrics
    )
}

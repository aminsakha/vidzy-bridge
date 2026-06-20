package ir.vidzy.app.util.extension

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.IdRes
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster

/** App Flavors */
val isBazaarVersion: Boolean
    get() = BuildConfig.FLAVOR == "bazaar"
val isPodBoxVersion: Boolean
    get() = BuildConfig.FLAVOR == "podbox"
val isPlayStoreVersion: Boolean
    get() = BuildConfig.FLAVOR == "playstore"
val isDirectVersion: Boolean
    get() = BuildConfig.FLAVOR == "direct"

const val RQ_SPEECH_REC = 102

/** Show fragment in a container */
fun FragmentActivity.showFragment(
    fragment: BaseFragment,
    @IdRes containerViewId: Int,
    hasAnim: Boolean = true,
) {
    val tag = fragment.fragmentTag() + System.currentTimeMillis().toString()
    val fragmentTransition = supportFragmentManager.beginTransaction()

    val fm = supportFragmentManager.findFragmentById(containerViewId)
    fm?.let { fragmentTransition.remove(it) }

    // in & out transitions
    if (hasAnim) fragmentTransition.setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
    fragmentTransition.replace(containerViewId, fragment, tag)
    fragmentTransition.commit()
}

fun FragmentActivity.switchFragment(
    fragment: Fragment,
    @IdRes containerViewId: Int,
    hasAnim: Boolean = true,
    tag: String = fragment::class.java.simpleName,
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

fun Activity.sharePost(text: String, imageUri: Uri? = null) {
    val sendIntent = Intent(Intent.ACTION_SEND)
    imageUri?.let {
        // sharing image
        sendIntent.type = "image/*"
        sendIntent.putExtra(Intent.EXTRA_TEXT, text)
        sendIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
    }
        ?: kotlin.run {
            // share text
            sendIntent.type = "text/plain"
            sendIntent.putExtra(Intent.EXTRA_TEXT, text)
        }

    sendIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    startActivity(Intent.createChooser(sendIntent, getString(R.string.share_menu_title)))
}

/** Market staff */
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
        val marketUrl =
            when {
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
    }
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
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_detection_video_name))

        startActivityForResult(i, RQ_SPEECH_REC)
    }
}

/** soft key */
fun Activity.closeSoftKey() {
    this.currentFocus?.let { view ->
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }
}

fun Activity.initializeUsageTimerLocker(exitView: View, onExitClick: () -> Unit) {
    exitView.setVidzyClickListener {
        onExitClick()
        finishAffinity()
    }
}

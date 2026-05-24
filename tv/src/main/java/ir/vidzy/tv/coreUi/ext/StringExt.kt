package ir.vidzy.tv.coreUi.ext

import android.os.Build
import android.text.Html
import android.text.Spanned
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.model.Stream

fun String?.createImageUrl(): String {
    return if (this?.contains("http") == true)
        this
    else
        RuntimeConfig.env.imageBaseUrl + this
}

fun Long.formatVideoTime(): String {
    if (this <= 0) return "00:00"
    val totalSeconds = this / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

fun Stream.authHeaders(): Map<String, String> =
    mapOf("Authorization" to "Bearer $userToken")

fun String.onlyContainNumber(): Boolean {
    return contains(Regex("^[\\u06F0-\\u06F90-9]*\$"))
}

fun String.htmlToString(): Spanned {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY)
    } else {
        Html.fromHtml(this)
    }
}
package ir.kidzyland.story.view.utils.extension

import android.os.Build
import android.text.Editable
import android.text.Html
import android.text.Spanned

fun String.onlyContainNumber(): Boolean {
    return contains(Regex("^[\\u06F0-\\u06F90-9]*\$"))
}

fun String.containPhoneNumber(): Boolean {
    return contains(Regex("[\\u06F0-\\u06F90-9]{11}")) || contains(Regex("[\\u06F0-\\u06F90-9]{10}"))
}

fun String.containForbiddenNames(): Boolean {
    return equals("ادمین")
            || contains("ادمین ")
            || contains(" ادمین")
            || equals("مدیر")
            || contains("مدیر ")
            || contains(" مدیر")
            || equals("مدیریت")
            || contains(" مدیریت")
            || contains("مدیریت ")
            || equals("admin", ignoreCase = true)
            || contains(" admin", ignoreCase = true)
            || contains("admin ", ignoreCase = true)
}

fun String.htmlToString(): Spanned {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY)
    } else {
        Html.fromHtml(this)
    }
}

fun String.toSeconds() : Long {
    val h1 = split(":").toTypedArray()
    val minute = h1[0].toInt()
    val second = h1[1].toInt()
    return (second + 60 * minute).toLong()
}
fun Long.millisToTimeString(): String {
    val totalSeconds = this / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

fun String.toEditable(): Editable =  Editable.Factory.getInstance().newEditable(this)
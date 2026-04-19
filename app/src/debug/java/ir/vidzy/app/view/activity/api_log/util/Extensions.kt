package ir.vidzy.app.view.activity.api_log.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi

fun String?.prettyPrintJson(): String {
    if (this.isNullOrBlank()) return "-- Empty --"

    return try {
        val moshi = Moshi.Builder().build()
        val adapter: JsonAdapter<Any> = moshi.adapter(Any::class.java)
        val jsonObject = adapter.fromJson(this)
        adapter.indent("  ").toJson(jsonObject)
    } catch (e: Exception) {
        this
    }
}

fun String.highlight(text: String, color: Color): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString(this)
    val startIndex = this.indexOf(text, ignoreCase = true)
    if (startIndex == -1) return AnnotatedString(this)
    return buildAnnotatedString {
        append(this@highlight.substring(0, startIndex))
        withStyle(style = SpanStyle(background = color)) {
            append(this@highlight.substring(startIndex, startIndex + text.length))
        }
        append(this@highlight.substring(startIndex + text.length))
    }
}

fun Context.copyToClipboard(label: String, text: String) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
}

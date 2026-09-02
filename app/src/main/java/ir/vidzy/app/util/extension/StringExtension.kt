package ir.vidzy.app.util.extension

import android.os.Build
import android.text.Html
import android.text.Spanned

fun String.htmlToString(): Spanned {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY)
    } else {
        Html.fromHtml(this)
    }
}

fun String.keepSubstringAfterDelimiter(delimiter: String): String {
    val index = this.indexOf(delimiter)
    return if (index != -1) this.substring(index, this.length) else this
}

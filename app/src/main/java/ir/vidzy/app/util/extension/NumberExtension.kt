package ir.vidzy.app.util.extension

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import java.text.DecimalFormat
import java.text.NumberFormat


fun Long.toCurrency(): String {
    val decFormat = DecimalFormat("###,###")
    return decFormat.format(this)
}

fun Int.toCurrency(): String {
    return toLong().toCurrency()
}


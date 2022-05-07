package ir.vidzy.app.util.extension

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import java.text.NumberFormat


fun Long.toCurrency(): String {
    val numberFormat = NumberFormat.getCurrencyInstance()
    numberFormat.maximumFractionDigits = 0
    return numberFormat.format(this).replace("[^0123456789.,]".toRegex(), "")
}

fun Int.toCurrency(): String {
    return toLong().toCurrency()
}


package ir.vidzy.app.util.extension

import java.text.DecimalFormat
import saman.zamani.persiandate.PersianDate
import saman.zamani.persiandate.PersianDateFormat

fun Long.toCurrency(): String {
    val decFormat = DecimalFormat("###,###")
    return decFormat.format(this)
}

fun Int.toCurrency(): String {
    return toLong().toCurrency()
}

fun Long.toPresentationDate(): String {
    val pdate = PersianDate(this)
    val pdformater1 = PersianDateFormat("Y/m/d")
    pdformater1.format(pdate) // 1396/05/20

    return "${
        pdate.shMonth
    }/ ${pdate.shMonth} / ${pdate.shYear}"
}

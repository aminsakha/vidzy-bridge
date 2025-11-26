package ir.vidzy.app.util.extension

import saman.zamani.persiandate.PersianDate
import saman.zamani.persiandate.PersianDateFormat

fun Long.toPersianDateText(): String {
    val persianDate = PersianDate(this)
    val persianFormat = PersianDateFormat("l j F") // l=روز هفته، j=روز ماه، F=ماه
    val formattedDate = persianFormat.format(persianDate)

    return formattedDate
}

fun Long.toPersianEndDate(): String {
    val persianDate = PersianDate(this)
    val dayOfWeek = PersianDateFormat("l").format(persianDate)
    val hour = PersianDateFormat("H").format(persianDate)

    return "${if (hour == "00") 24 else hour} روز $dayOfWeek"
}

val getCurrentTimeMillis = System.currentTimeMillis()

val oneDayMillis = 24 * 60 * 60 * 1000L

fun Long.isLessThanOneDay(): Boolean {
    val diff = this - System.currentTimeMillis()
    return diff in 1 until oneDayMillis
}

fun Long.getHoursFromMillis(): String {
    val persianDate = PersianDate(this)
    return PersianDateFormat("H").format(persianDate)
}
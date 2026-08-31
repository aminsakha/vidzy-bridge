package ir.kidzyland.story.view.utils.extension

import saman.zamani.persiandate.PersianDate
import saman.zamani.persiandate.PersianDateFormat

fun Long.toPersianDateText(): String {
    val persianDate = PersianDate(this)

    val dayNumber = persianDate.shDay
    val monthName = PersianDateFormat("F").format(persianDate)

    val dayWord = dayNumberToWord(dayNumber)

    return "$dayWord $monthName"
}

fun Long.toPersianEndDate(): String {
    val persianDate = PersianDate(this)

    val hour = PersianDateFormat("H").format(persianDate)
    val day = PersianDateFormat("j").format(persianDate)
    val month = PersianDateFormat("F").format(persianDate)

    val displayHour = if (hour == "00") "24" else hour.removePrefix("0")

    return "$displayHour ${dayNumberToWord(day.toInt())} $month"
}

fun Long.toDayAndMonth(): String {
    val persianDate = PersianDate(this)
    val persianFormat = PersianDateFormat("F") // ماه به حروف
    val monthName = persianFormat.format(persianDate)
    val day = persianDate.shDay

    val dayWord = dayNumberToWord(day)
    return "$dayWord $monthName"
}

fun dayNumberToWord(day: Int): String {
    val words =
        mapOf(
            1 to "یکم",
            2 to "دوم",
            3 to "سوم",
            4 to "چهارم",
            5 to "پنجم",
            6 to "ششم",
            7 to "هفتم",
            8 to "هشتم",
            9 to "نهم",
            10 to "دهم",
            11 to "یازدهم",
            12 to "دوازدهم",
            13 to "سیزدهم",
            14 to "چهاردهم",
            15 to "پانزدهم",
            16 to "شانزدهم",
            17 to "هفدهم",
            18 to "هجدهم",
            19 to "نوزدهم",
            20 to "بیستم",
            21 to "بیست‌ویکم",
            22 to "بیست‌ودوم",
            23 to "بیست‌وسوم",
            24 to "بیست‌وچهارم",
            25 to "بیست‌وپنجم",
            26 to "بیست‌وششم",
            27 to "بیست‌وهفتم",
            28 to "بیست‌وهشتم",
            29 to "بیست‌ونهم",
            30 to "سی‌ام",
            31 to "سی‌ویکم",
        )
    return words[day] ?: day.toString()
}

val currentTimeMillis
    get() = System.currentTimeMillis()

val oneDayMillis = 24 * 60 * 60 * 1000L

fun Long.isLessThanOneDay(): Boolean {
    val diff = this - System.currentTimeMillis()
    return diff in 1 until oneDayMillis
}

fun Long.getHoursFromMillis(): String {
    val persianDate = PersianDate(this)
    return PersianDateFormat("H").format(persianDate)
}

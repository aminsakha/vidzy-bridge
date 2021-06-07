package ir.vidzy.app.util.extension

fun String.onlyContainNumber(): Boolean {
    return contains(Regex("^[\\u06F0-\\u06F90-9]*\$"))
}

fun String.containPhoneNumber(): Boolean {
    return contains(Regex("[\\u06F0-\\u06F90-9]{11}")) || contains(Regex("[\\u06F0-\\u06F90-9]{10}"))
}
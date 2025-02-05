package ir.vidzy.domain.model

data class TimerModel(
    var day: Int,
    var hour: Long,
    var minute: Long,
    var seconds: Long
) {

    fun getHour(): String {
        return if (hour / 10 == 0L)
            "0$hour"
        else
            hour.toString()
    }

    fun getMinute(): String {
        return if (minute / 10 == 0L)
            "0$minute"
        else
            minute.toString()
    }

    fun getSecond(): String {
        return if (seconds / 10 == 0L)
            "0$seconds"
        else
            seconds.toString()
    }

    fun isPositive() = day > 0 || hour > 0 || minute > 0 || seconds > 0

    fun getTimeSec() = (day * 24 * 60 * 60) + (hour * 3600) + (minute * 60) + seconds

    fun getTimeMilSec() = ((day * 24 * 60 * 60) + (hour * 3600) + (minute * 60) + seconds) * 1000


}
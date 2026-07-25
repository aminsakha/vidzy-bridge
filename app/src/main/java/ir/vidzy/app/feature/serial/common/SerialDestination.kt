package ir.vidzy.app.feature.serial.common

interface SerialDestination {
    data object SeasonList : SerialDestination
    data class SingleSerial(val entityId: Long, val seasonId: Long) : SerialDestination
}
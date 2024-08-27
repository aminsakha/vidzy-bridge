package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.util.getCurrentTime
import ir.kidzyland.story.util.getDaySeconds
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.extension.toEvent

open class BaseViewModel : ViewModel() {

    var loading = MutableLiveData<Boolean>()
    var loadingMore = MutableLiveData<Boolean>()
    var notLoggedIn = MutableLiveData<Boolean>()
    var errorEvent = MutableLiveData<ErrorEvent>()
    var messageEvent = MutableLiveData<MessageEvent>()
    var nightMode: MutableLiveData<String> = MutableLiveData()

    fun startLoading() {
        loading.value = true
    }

    fun startLoadingMore() {
        loadingMore.value = true
    }

    fun isLoading(): Boolean = loading.value == true || loadingMore.value == true

    fun stopLoading() {
        loading.value = false
        loadingMore.value = false
    }

    fun isLoggedIn(): Boolean {
        notLoggedIn.value?.let {
            return !it
        } ?: kotlin.run { return true }
    }


    fun handleError(error: Error) {
        stopLoading()
        when (error) {
            is Error.NotLoggedIn, Error.TokenExpired -> {
                notLoggedIn.value = true
            }
            else -> errorEvent.value = error.toEvent()
        }

    }

    fun updateNightMode(mode: String, startDay: String, endDay: String) {
        nightMode.value = if (mode == NightMode.AUTO.name) {
            val currentTimeSec = getDaySeconds(getCurrentTime())
            val startDaySec = getDaySeconds(startDay)
            val endDaySec = getDaySeconds(endDay)

            if (currentTimeSec < startDaySec || currentTimeSec > endDaySec) {
                NightMode.NIGHT.name
            } else {
                NightMode.DAY.name
            }
        } else {
            mode
        }
    }

    enum class NightMode(mode: String) {
        DAY("day"),
        NIGHT("night"),
        AUTO("auto")
    }
}
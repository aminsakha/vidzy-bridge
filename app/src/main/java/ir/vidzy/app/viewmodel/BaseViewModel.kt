package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.util.messageHandler.SuccessEvent
import ir.vidzy.domain.base.Error

open class BaseViewModel() :
    ViewModel() {

    val loading = MutableLiveData<Boolean>()
    val notLoggedIn = MutableLiveData<Boolean>()
    val errorEvent = MutableLiveData<ErrorEvent>()
    val messageEvent = MutableLiveData<MessageEvent>()
    val successEvent = MutableLiveData<SuccessEvent>()
    val closeActivity = MutableLiveData<Boolean>()

    private val internetDisconnected = MutableLiveData<Boolean>()
    fun setNoInternet() {
        internetDisconnected.value = true
    }

    fun getInternetConnection(): MutableLiveData<Boolean> {
        return internetDisconnected
    }

    fun startLoading() {
        loading.value = true
    }

    fun isLoading(): Boolean = loading.value == true

    fun stopLoading() {
        loading.value = false
    }

    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            notLoggedIn.value = true
        else
            errorEvent.value = error.toEvent()
    }

    fun showSuccess(message: String) {
        successEvent.value = SuccessEvent(text = message)
    }
}

package ir.vidzy.app.viewmodel

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ir.vidzy.app.R
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.VidzyApp
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.domain.base.Error

open class BaseViewModel : ViewModel() {

    var loading = MutableLiveData<Boolean>()
    var notLoggedIn = MutableLiveData<Boolean>()
    var errorEvent = MutableLiveData<ErrorEvent>()
    var messageEvent = MutableLiveData<MessageEvent>()

    fun startLoading() {
        loading.value = true
    }

    fun isLoading(): Boolean = loading.value == true

    fun stopLoading() {
        loading.value = false
    }

    fun isLoggedIn() : Boolean {
        notLoggedIn.value?.let {
            return !it
        } ?: kotlin.run { return true }
    }

    fun hasConnection(): Boolean {
        if (!VidzyApp.hasInternetConnection) {
            errorEvent.value = R.string.error_no_network.toErrorEvent()
            return false
        }

        return true
    }

    fun noConnection(): Boolean = !hasConnection()

    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            notLoggedIn.value = true
        else
            errorEvent.value = error.toEvent()
    }
}
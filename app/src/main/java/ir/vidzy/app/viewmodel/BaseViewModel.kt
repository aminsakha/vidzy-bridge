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

    val loading = MutableLiveData<Boolean>()
    val notLoggedIn = MutableLiveData<Boolean>()
    val noConnectionError = MutableLiveData<Boolean>()
    val errorEvent = MutableLiveData<ErrorEvent>()
    val messageEvent = MutableLiveData<MessageEvent>()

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
            noConnectionError.value = true
            return false
        }

        noConnectionError.value = false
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
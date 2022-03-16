package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.App
import ir.kidzyland.story.R
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.extension.toErrorEvent
import ir.kidzyland.story.view.utils.extension.toEvent

open class BaseViewModel : ViewModel() {

    var loading = MutableLiveData<Boolean>()
    var loadingMore = MutableLiveData<Boolean>()
    var notLoggedIn = MutableLiveData<Boolean>()
    var errorEvent = MutableLiveData<ErrorEvent>()
    var messageEvent = MutableLiveData<MessageEvent>()
    val noConnectionError = MutableLiveData<Boolean>()
    val serverError = MutableLiveData<Boolean>()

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

    fun hasConnection(): Boolean {
        if (!App.hasInternetConnection) {
            errorEvent.value = R.string.error_no_network.toErrorEvent()
            noConnectionError.value = true
            return false
        }

        return true
    }

    fun handleError(error: Error) {
        stopLoading()
        when (error) {
            is Error.NotLoggedIn, Error.TokenExpired -> {
                notLoggedIn.value = true
            }
            is Error.Internet -> {
                noConnectionError.value = true
                errorEvent.value = R.string.error_no_network_try_again.toErrorEvent()
            }
            is Error.ServerError -> {
                serverError.value = true
                errorEvent.value = error.toEvent()
            }
            else -> errorEvent.value = R.string.error_server_unknown.toErrorEvent()
        }

    }
}
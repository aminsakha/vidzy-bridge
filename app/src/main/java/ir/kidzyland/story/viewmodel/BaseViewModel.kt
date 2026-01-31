package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.Result.Success
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.ThemeHelper
import ir.kidzyland.story.view.utils.extension.toEvent
import javax.inject.Inject

open class BaseViewModel() : ViewModel() {


    @Inject
    lateinit var themeHelper: ThemeHelper

    var loading = MutableLiveData<Boolean>()
    var loadingMore = MutableLiveData<Boolean>()
    var notLoggedIn = MutableLiveData<Boolean>()
    var errorEvent = MutableLiveData<ErrorEvent>()
    var messageEvent = MutableLiveData<MessageEvent>()
    val closeActivity = MutableLiveData<Boolean>()

    var isNightMode = MutableLiveData<Boolean>()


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

    fun closeActivity() {
        closeActivity.value = true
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

    /**
     * night mode logins
     */
    fun updateNightMode()  {
        themeHelper.updateNightMode()
        isNightMode.value = themeHelper.isNightMode
    }

    fun getNightModeState() = themeHelper.getNightMode()

    fun isNightMode() = isNightMode.value == true

    fun changeNighMode(nightMode: NightModeUiModel) {
        themeHelper.changeNightMode(nightMode)
        isNightMode.value = themeHelper.isNightMode
    }

    fun <DomainModel : Any> Result<DomainModel>?.loadResult(
        isLoading:((Boolean)-> Unit)={},
        isErrorHandled: ((Result.Error) -> Boolean) = { false },
        handleRetry: (showRetry: Boolean) -> Unit = {},
        onSuccess: (Success<DomainModel>) -> Unit
    ) {
        handleRetry(false)
        isLoading(true)
        startLoading()
        when (val result = this@loadResult ?: Result.Error(error = Error.Unknown)) {
            is Success<DomainModel> -> {
                onSuccess(result)
            }

            is Result.Error -> {
                handleRetry(true)
                if (isErrorHandled(result).not()) {
                    handleError(error = result.error)
                }
            }
        }
        stopLoading()
        isLoading(false)
    }
}
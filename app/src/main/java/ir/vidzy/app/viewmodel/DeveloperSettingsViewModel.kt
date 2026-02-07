package ir.vidzy.app.viewmodel

import android.os.Build
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.runtime.EnvironmentType
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.base.Result.Error
import ir.vidzy.domain.base.Result.Success
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.favorite.GetFavouritesAndCacheUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeveloperSettingsViewModel
@Inject
constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getFavouritesAndCacheUseCase: GetFavouritesAndCacheUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
    private val profileRepository: IAuthRepository
) : BaseViewModel() {

    val isProduction: MutableLiveData<Boolean> = MutableLiveData(RuntimeConfig.env.isProduction)
    val accessToken: MutableLiveData<String?> = MutableLiveData(RuntimeConfig.accessToken)
    val refreshToken: MutableLiveData<String?> = MutableLiveData(RuntimeConfig.refreshToken)
    val userAndDeviceInfo: MutableLiveData<String> = MutableLiveData()
    val restartEventFromScratch = MutableLiveData<Boolean>()
    val refreshTokenLoading: MutableLiveData<Boolean> = MutableLiveData(false)

    private var currentUserName: String? = null

    init {
        userAndDeviceInfo.value = buildDeviceInfo()
        getProfileInfo()
    }

    fun setEnvironmentVariables(isProduction: Boolean) {

        updateEnvironmentFlag(isProduction)
        RuntimeConfig.refreshToken = null
        RuntimeConfig.accessToken = null
        refreshToken.value = null
        accessToken.value = null
        Log.d(
            "DeveloperSettings",
            "Environment switched to ${if (isProduction) "Production" else "Sandbox"}",
        )
        viewModelScope.launch {
            RuntimeConfig.setEnvironment(if (isProduction) EnvironmentType.PRODUCTION else EnvironmentType.SANDBOX)
            delay(1000)
            restartEventFromScratch.postValue(false)
        }

    }

    private fun updateEnvironmentFlag(value: Boolean) {
        isProduction.value = value
    }

    fun setAccessToken(accessToken: String) {
        RuntimeConfig.accessToken = accessToken.ifBlank { null }
        Logger.d("inside of setAccessToken ${RuntimeConfig.accessToken}")
        if (!RuntimeConfig.accessToken.isNullOrBlank()) {
            Logger.d("inside if of setAccessToken")
        }
    }

    fun setRefreshToken() {
        val token = refreshToken.value
        if (token.isNullOrBlank()) {
            clearTokens()
            return
        }
        if (refreshTokenLoading.value == true) return

        RuntimeConfig.refreshToken = token
        RuntimeConfig.accessToken = null

        viewModelScope.launch {
            refreshTokenLoading.value = true
            try {
                handleManualRefreshTokenLogin(token)
            } catch (exception: Exception) {
                handleRefreshTokenException(exception)
            } finally {
                refreshTokenLoading.value = false
            }
        }
    }

    private fun clearTokens() {
        RuntimeConfig.refreshToken = null
        RuntimeConfig.accessToken = null
        refreshToken.value = null
        accessToken.value = null
    }

    private suspend fun handleManualRefreshTokenLogin(token: String) {
        updateSubscriptionStatusUseCase()
        val result = profileRepository.loginUserWithManualRefreshToken(token)

        when (result) {
            is Error -> {
                Logger.e("Manual refresh token login failed: ${result.error}")
                accessToken.postValue(null)
                messageEvent.postValue(MessageEvent(textRes = R.string.dev_settings_refresh_token_error))
                messageEvent.postValue(MessageEvent(text = result.error.message ?: ""))
            }

            is Success -> {
                val newAccessToken = result.data
                if (newAccessToken.isBlank()) {
                    accessToken.postValue(null)
                    return
                }
                messageEvent.postValue(MessageEvent(textRes = R.string.succeeded))
                setAccessToken(newAccessToken)
                accessToken.postValue(newAccessToken)
                getProfileInfo()
                getFavouritesAndCacheUseCase()
                delay(3000)
                restartEventFromScratch.postValue(true)
                Logger.d("DeveloperSettings", "Manual refresh token login succeeded")
            }
        }
    }

    private fun handleRefreshTokenException(exception: Exception) {
        accessToken.postValue(null)
        messageEvent.postValue(MessageEvent(textRes = R.string.dev_settings_refresh_token_error))
        messageEvent.postValue(MessageEvent(text = exception.message ?: ""))
    }

    private fun buildDeviceInfo(): String {
        val envName = if (RuntimeConfig.env.isProduction) "Production" else "Sandbox"
        return buildString {
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            append("\nOS Version: ${Build.VERSION.SDK_INT}")
            append("\nApp Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            append("\nEnvironment: $envName")
            append("\nBase URL: ${RuntimeConfig.env.apiBaseUrl}")
        }
    }

    private fun getProfileInfo() {
        viewModelScope.launch {
            getUserProfileUseCase().collectLatest { result ->
                if (result == null) return@collectLatest
                currentUserName = result.name
                val info = buildString {
                    append(buildDeviceInfo())
                    append("\nName: ${result.name ?: "-"}")
                    append("\nSSO ID: ${result.ssoId}")
                    result.phoneNumber?.let { append("\nPhone: $it") }
                }
                userAndDeviceInfo.postValue(info)
            }
        }
    }
}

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
import ir.vidzy.domain.base.Result.Error
import ir.vidzy.domain.base.Result.Success
import ir.vidzy.domain.model.environment.EnvironmentType
import ir.vidzy.domain.usecase.authentication.GetRefreshTokenUseCase
import ir.vidzy.domain.usecase.authentication.GetTokenUseCase
import ir.vidzy.domain.usecase.authentication.LoginUserUseCase
import ir.vidzy.domain.usecase.authentication.SetAccessTokenUseCase
import ir.vidzy.domain.usecase.authentication.SetRefreshTokenUseCase
import ir.vidzy.domain.usecase.environment.GetEnvironmentApiBaseUrlUseCase
import ir.vidzy.domain.usecase.environment.IsProductionEnvironmentUseCase
import ir.vidzy.domain.usecase.environment.SetEnvironmentUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeveloperSettingsViewModel
@Inject
constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val loginUserWithManualRefreshToken: LoginUserUseCase,
    private val getTokenUseCase: GetTokenUseCase,
    private val isProductionEnvironmentUseCase: IsProductionEnvironmentUseCase,
    private val setEnvironmentUseCase: SetEnvironmentUseCase,
    private val getRefreshTokenUseCase: GetRefreshTokenUseCase,
    private val setAccessTokenUseCase: SetAccessTokenUseCase,
    private val setRefreshTokenUseCase: SetRefreshTokenUseCase,
    private val getEnvironmentApiBaseUrlUseCase: GetEnvironmentApiBaseUrlUseCase,
) : BaseViewModel() {

    val isProduction: MutableLiveData<Boolean> = MutableLiveData(isProductionEnvironmentUseCase())
    val accessToken: MutableLiveData<String?> = MutableLiveData(getTokenUseCase())
    val refreshToken: MutableLiveData<String?> = MutableLiveData(getRefreshTokenUseCase())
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
        refreshToken.value = null
        accessToken.value = null
        Log.d(
            "DeveloperSettings",
            "Environment switched to ${if (isProduction) "Production" else "Sandbox"}",
        )
        viewModelScope.launch {
            setEnvironmentUseCase(isProduction)
            delay(1000)
            restartEventFromScratch.postValue(false)
        }

    }

    private fun updateEnvironmentFlag(value: Boolean) {
        isProduction.value = value
    }

    fun setAccessToken(accessToken: String) {
        setAccessTokenUseCase(accessToken)
        Logger.d("inside of setAccessToken ${getTokenUseCase()}")
    }

    fun setRefreshToken() {
        val token = refreshToken.value
        if (token.isNullOrBlank()) {
            clearTokens()
            return
        }
        if (refreshTokenLoading.value == true) return

        setRefreshTokenUseCase(refreshToken = token)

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
        // FIXME: Needs to be considerate
//        setRefreshTokenUseCase(refreshToken = null)
//        setAccessTokenUseCase(accessToken = null)
        refreshToken.value = null
        accessToken.value = null
    }

    private suspend fun handleManualRefreshTokenLogin(token: String) {
        when (val result = loginUserWithManualRefreshToken(token)) {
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
        val envName =
            if (isProductionEnvironmentUseCase()) EnvironmentType.PRODUCTION.name else EnvironmentType.SANDBOX.name
        return buildString {
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            append("\nOS Version: ${Build.VERSION.SDK_INT}")
            append("\nApp Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            append("\nEnvironment: $envName")
            append("\nBase URL: ${getEnvironmentApiBaseUrlUseCase()}")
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

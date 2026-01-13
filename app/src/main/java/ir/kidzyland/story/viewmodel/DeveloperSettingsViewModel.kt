package ir.kidzyland.story.viewmodel

import android.os.Build
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.data.runtime.EnvironmentType
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IAuthRepository
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

@HiltViewModel
class DeveloperSettingsViewModel
@Inject
constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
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
        val result = profileRepository.loginUserWithManualRefreshToken(token)

        when (result) {
            is Result.Error -> {
                Logger.e("Manual refresh token login failed: ${result.error}")
                accessToken.postValue(null)
                val errorMessage = when (val error = result.error) {
                    is ir.kidzyland.domain.base.Error.ServerError -> error.errorMessage
                    else -> error.message
                }
                postRefreshTokenErrorMessage(errorMessage)
            }

            is Result.Success -> {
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
        postRefreshTokenErrorMessage(exception.message)
    }

    private fun postRefreshTokenErrorMessage(message: String?) {
        val trimmedMessage = message?.takeIf { it.isNotBlank() }
        if (trimmedMessage != null) {
            messageEvent.postValue(MessageEvent(text = trimmedMessage))
        } else {
            messageEvent.postValue(MessageEvent(textRes = R.string.dev_settings_refresh_token_error))
        }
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
            profileRepositoryUseCase.getUserProfile(true).collectLatest { result ->
                when (result) {
                    is Result.Error -> Unit
                    is Result.Success -> {
                        val user = result.data
                        currentUserName = user.name
                        val info = buildString {
                            append(buildDeviceInfo())
                            append("\nName: ${user.name ?: "-"}")
                            append("\nSSO ID: ${user.ssoId}")
                            user.phoneNumber?.let { append("\nPhone: $it") }
                        }
                        userAndDeviceInfo.postValue(info)
                    }
                }
            }
        }
    }
}

package ir.kidzyland.story.viewmodel

import android.os.Build
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.environment.EnvironmentType
import ir.kidzyland.domain.usecases.auth.AddSavedRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.GetRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.GetSavedRefreshTokensUseCase
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.domain.usecases.auth.LoginUserUseCase
import ir.kidzyland.domain.usecases.auth.RemoveSavedRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.SetAccessTokenUseCase
import ir.kidzyland.domain.usecases.auth.SetRefreshTokenUseCase
import ir.kidzyland.domain.usecases.environment.GetEnvironmentApiBaseUrlUseCase
import ir.kidzyland.domain.usecases.environment.IsProductionEnvironmentUseCase
import ir.kidzyland.domain.usecases.environment.SetEnvironmentUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.AppLog
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
    private val getSavedRefreshTokensUseCase: GetSavedRefreshTokensUseCase,
    private val addSavedRefreshTokenUseCase: AddSavedRefreshTokenUseCase,
    private val removeSavedRefreshTokenUseCase: RemoveSavedRefreshTokenUseCase,
) : BaseViewModel() {

    val isProduction: MutableLiveData<Boolean> = MutableLiveData(isProductionEnvironmentUseCase())
    val accessToken: MutableLiveData<String?> = MutableLiveData(getTokenUseCase())
    val refreshToken: MutableLiveData<String?> = MutableLiveData(getRefreshTokenUseCase())
    val userAndDeviceInfo: MutableLiveData<String> = MutableLiveData()
    val restartEventFromScratch = MutableLiveData<Boolean>()
    val refreshTokenLoading: MutableLiveData<Boolean> = MutableLiveData(false)
    val copyTokenEvent = MutableLiveData<Boolean>()
    val pasteTokenEvent = MutableLiveData<Boolean>()
    val exportTokensEvent = MutableLiveData<String>()
    val importTokensEvent = MutableLiveData<Boolean>()
    val savedTokens: MutableLiveData<List<ir.kidzyland.domain.models.auth.SavedToken>> =
        MutableLiveData(emptyList())

    val isTokensExpanded = MutableLiveData(false)
    val isUserInfosExpanded = MutableLiveData(false)

    private var currentUserName: String? = null

    init {
        userAndDeviceInfo.value = buildDeviceInfo()
        getProfileInfo()
        loadSavedTokens()
    }

    fun toggleTokensExpanded() {
        isTokensExpanded.value = isTokensExpanded.value?.not()
    }

    fun toggleUserInfosExpanded() {
        isUserInfosExpanded.value = isUserInfosExpanded.value?.not()
    }

    private fun loadSavedTokens() {
        savedTokens.value = getSavedRefreshTokensUseCase()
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
            delay(500)
            restartEventFromScratch.postValue(false)
        }
    }

    private fun updateEnvironmentFlag(value: Boolean) {
        isProduction.value = value
    }

    fun setAccessToken(accessToken: String) {
        setAccessTokenUseCase(accessToken)
        AppLog.d("inside of setAccessToken ${getTokenUseCase()}")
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

    fun onCopyTokenClick() {
        copyTokenEvent.value = true
    }

    fun onPasteTokenClick() {
        pasteTokenEvent.value = true
    }

    fun onSaveTokenClick() {
        val token = refreshToken.value
        if (!token.isNullOrBlank()) {
            addSavedRefreshTokenUseCase(token, currentUserName)
            loadSavedTokens()
            messageEvent.postValue(MessageEvent(textRes = R.string.succeeded))
        }
    }

    fun onRemoveTokenClick(token: String) {
        removeSavedRefreshTokenUseCase(token)
        loadSavedTokens()
        messageEvent.postValue(MessageEvent(textRes = R.string.succeeded))
    }

    fun onAppClick() {
        messageEvent.postValue(MessageEvent(text = "App-specific action triggered"))
    }

    fun onPwaClick() {
        messageEvent.postValue(MessageEvent(text = "PWA-specific action triggered"))
    }

    fun onImportClick() {
        importTokensEvent.value = true
    }

    fun importTokens(text: String) {
        if (text.isBlank()) return
        val tokens = text.split(",").map { it.trim() }.filter { it.isNotBlank() }
        if (tokens.isEmpty()) return

        // Add them in reverse order to maintain the original order since addSavedRefreshToken adds
        // to the top (index 0)
        tokens.reversed().forEach { addSavedRefreshTokenUseCase(it, "Imported") }
        loadSavedTokens()
        messageEvent.postValue(MessageEvent(textRes = R.string.succeeded))
    }

    fun onExportClick() {
        val tokens = savedTokens.value ?: emptyList()
        if (tokens.isNotEmpty()) {
            exportTokensEvent.value = tokens.joinToString(",") { it.token }
        } else {
            messageEvent.postValue(MessageEvent(text = "No tokens to export"))
        }
    }

    private fun clearTokens() {
        refreshToken.value = null
        accessToken.value = null
    }

    private suspend fun handleManualRefreshTokenLogin(token: String) {
        when (val result = loginUserWithManualRefreshToken(token)) {
            is Result.Error -> {
                AppLog.e("Manual refresh token login failed: ${result.error}")
                accessToken.postValue(null)
                val errorMessage =
                    when (val error = result.error) {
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
                AppLog.d("DeveloperSettings", "Manual refresh token login succeeded")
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
            messageEvent.postValue(
                MessageEvent(textRes = R.string.dev_settings_refresh_token_error)
            )
        }
    }

    private fun buildDeviceInfo(): String {
        val envName =
            if (isProductionEnvironmentUseCase()) EnvironmentType.PRODUCTION.name
            else EnvironmentType.SANDBOX.name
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
            getUserProfileUseCase().collectLatest { user ->
                user?.let {
                    currentUserName = user.name
                    val name =
                        if (user.name.isNullOrBlank()) {
                            "-"
                        } else {
                            user.name
                        }
                    val info = buildString {
                        append(buildDeviceInfo())
                        append("\nName: $name")
                        append("\nSSO ID: ${user.ssoId}")
                        user.phoneNumber?.let { append("\nPhone: $it") }
                    }
                    userAndDeviceInfo.postValue(info)
                }
            }
        }
    }
}

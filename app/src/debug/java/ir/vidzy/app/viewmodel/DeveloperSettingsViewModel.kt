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
import ir.vidzy.domain.usecase.authentication.AddSavedRefreshTokenUseCase
import ir.vidzy.domain.usecase.authentication.GetRefreshTokenUseCase
import ir.vidzy.domain.usecase.authentication.GetSavedRefreshTokensUseCase
import ir.vidzy.domain.usecase.authentication.GetTokenUseCase
import ir.vidzy.domain.usecase.authentication.LoginUserUseCase
import ir.vidzy.domain.usecase.authentication.RemoveSavedRefreshTokenUseCase
import ir.vidzy.domain.usecase.authentication.SetAccessTokenUseCase
import ir.vidzy.domain.usecase.authentication.SetRefreshTokenUseCase
import ir.vidzy.domain.usecase.environment.GetEnvironmentApiBaseUrlUseCase
import ir.vidzy.domain.usecase.environment.IsProductionEnvironmentUseCase
import ir.vidzy.domain.usecase.environment.SetEnvironmentUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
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
    val savedTokens: MutableLiveData<List<ir.vidzy.domain.model.SavedToken>> =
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
        // Handle App specific action
    }

    fun onPwaClick() {
        // Handle PWA specific action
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
            is Error -> {
                Logger.e("Manual refresh token login failed: ${result.error}")
                accessToken.postValue(null)
                messageEvent.postValue(
                    MessageEvent(textRes = R.string.dev_settings_refresh_token_error)
                )
                messageEvent.postValue(MessageEvent(text = result.error.message ?: ""))
            }

            is Success -> {
                val newAccessToken = result.data
                if (newAccessToken.isBlank()) {
                    accessToken.postValue(null)
                    return
                }

                // Save token if successful
                addSavedRefreshTokenUseCase(token, currentUserName)
                loadSavedTokens()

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

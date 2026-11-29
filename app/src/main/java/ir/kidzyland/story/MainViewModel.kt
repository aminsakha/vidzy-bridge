package ir.kidzyland.story

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.RemoteConfig
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.domain.usecases.environment.GetEnvironmentTypeUseCase
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getRemoteConfig: GetRemoteConfigUseCase,
    private val getBanners: GetBannersUseCase,
    getEnvironmentType: GetEnvironmentTypeUseCase,
) : ViewModel() {
    internal val splashEnvironment = if (BuildConfig.DEBUG) getEnvironmentType().name else null

    private var initialized = false
    var isInitializing by mutableStateOf(true)
        private set
    var isAppAccessEnabled = true
        private set
    internal var appUpdate by mutableStateOf<RemoteConfig?>(null)
        private set

    fun initialize() {
        if (initialized) return
        initialized = true
        viewModelScope.launch { getBanners() }
        viewModelScope.launch {
            try {
                val config = getRemoteConfig(BuildConfig.VERSION_CODE)
                if (config is Result.Success) {
                    isAppAccessEnabled = config.data.appAccessEnable
                    appUpdate = config.data.takeIf { it.updateUrl(BuildConfig.FLAVOR) != null }
                }
            } finally {
                isInitializing = false
            }
        }
    }

    fun dismissAppUpdate() {
        if (appUpdate?.isForceUpdate == false) appUpdate = null
    }
}

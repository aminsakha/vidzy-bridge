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
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getRemoteConfig: GetRemoteConfigUseCase,
    private val getBanners: GetBannersUseCase,
) : ViewModel() {
    private var initialized = false
    var isInitializing by mutableStateOf(true)
        private set
    var remoteConfig: RemoteConfig? = null
        private set
    fun initialize() {
        if (initialized) return
        initialized = true
        viewModelScope.launch {
            try {
                coroutineScope {
                    launch {
                        loadStartupData {
                            val result = getRemoteConfig(BuildConfig.VERSION_CODE)
                            if (result is Result.Success) remoteConfig = result.data
                        }
                    }
                    launch { loadStartupData { getBanners() } }
                }
            } finally {
                isInitializing = false
            }
        }
    }

    private suspend fun loadStartupData(load: suspend () -> Unit) {
        try {
            load()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // Startup can proceed without this optional data.
        }
    }
}

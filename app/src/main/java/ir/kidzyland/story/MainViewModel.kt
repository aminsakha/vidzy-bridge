package ir.kidzyland.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getRemoteConfig: GetRemoteConfigUseCase,
) : ViewModel() {
    private var initialized = false
    var isInitializing = true
        private set

    fun initialize() {
        if (initialized) return
        initialized = true
        viewModelScope.launch {
            try {
                getRemoteConfig(BuildConfig.VERSION_CODE)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                Unit
            } finally {
                isInitializing = false
            }
        }
    }
}

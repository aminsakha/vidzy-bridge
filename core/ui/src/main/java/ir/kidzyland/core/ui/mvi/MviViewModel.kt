package ir.kidzyland.core.ui.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Base ViewModel for screen-level MVI state holders.
 *
 * The public contract exposes only immutable state/effect streams and an action entry point.
 * Mutation helpers are protected so screens cannot bypass one-way data flow.
 */
abstract class MviViewModel<UiState, UiAction, SideEffect>(initialUiState: UiState) :
    ViewModel(), MviContract<UiState, UiAction, SideEffect> {

    private val mutableUiState = MutableStateFlow(initialUiState)
    override val uiState: StateFlow<UiState> = mutableUiState.asStateFlow()

    private val mutableSideEffect = MutableSharedFlow<SideEffect>(extraBufferCapacity = 64)
    override val sideEffect: Flow<SideEffect> = mutableSideEffect

    protected fun updateUiState(reducer: UiState.() -> UiState) {
        mutableUiState.update { currentState -> currentState.reducer() }
    }

    protected fun updateUiState(newUiState: UiState) {
        mutableUiState.update { newUiState }
    }

    protected fun emitSideEffect(effect: SideEffect) {
        viewModelScope.launch { mutableSideEffect.emit(effect) }
    }

    abstract override fun onAction(action: UiAction)
}

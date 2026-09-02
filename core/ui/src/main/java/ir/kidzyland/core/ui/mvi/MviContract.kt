package ir.kidzyland.core.ui.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Public UI-facing MVI contract for screens.
 *
 * Screens can observe state, observe one-time side effects, and send actions. State mutation stays
 * protected inside the MVI ViewModel implementation.
 */
interface MviContract<UiState, UiAction, SideEffect> {
    val uiState: StateFlow<UiState>

    val sideEffect: Flow<SideEffect>

    fun onAction(action: UiAction)
}

package ir.vidzy.tv.coreUi.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class BaseViewModel<State, Event>(initState: State) : ViewModel() {

    private val _uiState = MutableStateFlow(initState)
    val uiState: StateFlow<State> = _uiState.asStateFlow()
    val currentState: State
        get() = uiState.value

    private val _eventChannel = Channel<Event>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    protected fun setState(reducer: State.() -> State) {
        _uiState.update(reducer)
    }

    protected fun sendEvent(event: Event) {
        viewModelScope.launch {
            _eventChannel.send(event)
        }
    }

}
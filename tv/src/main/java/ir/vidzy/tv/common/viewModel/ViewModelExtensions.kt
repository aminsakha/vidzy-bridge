package ir.vidzy.tv.common.viewModel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

fun <T : Any> BaseViewModel<*, *>.loadNoResult(
    call: suspend () -> Result<T>,
    result: (Result<T>) -> Unit = {},
): Job {
    return viewModelScope.launch {
        runCatching { call() }
            .fold(onSuccess = { result(it) }, onFailure = { result(Result.Error(Error.Unknown)) })
    }
}

fun <T : Any> BaseViewModel<*, *>.loadResult(
    state: UiState<T>,
    call: suspend () -> Result<T>,
    result: (UiState<T>) -> Unit,
): Job {
    return viewModelScope.launch {
        if (state is UiState.Loading) return@launch
        result(UiState.Loading(state.data))
        runCatching { call() }
            .fold(
                onSuccess = {
                    when (it) {
                        is Result.Error -> result(UiState.Error(it.error, state.data))
                        is Result.Success<T> -> result(UiState.Data(it.data))
                    }
                },
                onFailure = { result(UiState.Error(Error.Unknown, state.data)) },
            )
    }
}

fun <T : Any> BaseViewModel<*, *>.loadList(
    state: UiState<ImmutableList<T>>,
    call: suspend () -> Result<List<T>>,
    result: (UiState<ImmutableList<T>>) -> Unit,
): Job {
    return viewModelScope.launch {
        if (state is UiState.Loading) return@launch
        result(UiState.Loading(state.data))
        runCatching { call() }
            .fold(
                onSuccess = {
                    when (it) {
                        is Result.Error -> result(UiState.Error(it.error, state.data))
                        is Result.Success<List<T>> ->
                            result(UiState.Data(it.data.toImmutableList()))
                    }
                },
                onFailure = { result(UiState.Error(Error.Unknown, state.data)) },
            )
    }
}

fun <T : Any> BaseViewModel<*, *>.loadFlow(
    state: UiState<T>,
    call: suspend () -> Flow<Result<T>>,
    result: (UiState<T>) -> Unit,
): Job {
    return viewModelScope.launch {
        if (state is UiState.Loading) return@launch
        result(UiState.Loading(state.data))
        call()
            .catch { result(UiState.Error(Error.Unknown, state.data)) }
            .collect {
                when (it) {
                    is Result.Error -> result(UiState.Error(it.error, state.data))
                    is Result.Success<T> -> result(UiState.Data(it.data))
                }
            }
    }
}

fun <T : Any> BaseViewModel<*, *>.loadPaging(
    state: UiState<PagingData<T>>,
    call: suspend () -> Flow<PagingData<T>>,
    result: (UiState<PagingData<T>>) -> Unit,
): Job {
    return viewModelScope.launch {
        if (state is UiState.Loading) return@launch
        result(UiState.Loading(state.data))
        call()
            .cachedIn(viewModelScope)
            .catch { result(UiState.Error(Error.Unknown, state.data)) }
            .collectLatest { result(UiState.Data(it)) }
    }
}

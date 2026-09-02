package ir.vidzy.tv.common.ext

import androidx.compose.runtime.Composable
import ir.vidzy.tv.common.viewModel.UiState

fun <T, K> UiState<T>.map(mapper: (T) -> K): UiState<K> {
    return when (this) {
        is UiState.Data<T> -> UiState.Data(mapper(this.data))
        is UiState.Error<T> -> UiState.Error(this.error, this.data?.let { mapper(it) })
        is UiState.Loading<T> -> UiState.Loading(this.data?.let { mapper(it) })
        UiState.NotLoaded -> UiState.NotLoaded
    }
}

fun <T> UiState<T>.onData(call: (T) -> Unit) {
    if (this is UiState.Data) {
        call(this.data)
    }
}

@Composable
fun <T> UiState<T>.onDataComposable(call: @Composable (T) -> Unit) {
    if (this is UiState.Data) {
        call(this.data)
    }
}

fun <T> UiState<T>.onLoading(call: (UiState.Loading<T>) -> Unit) {
    if (this is UiState.Loading) {
        call(this)
    }
}

@Composable
fun <T> UiState<T>.onLoadingComposable(call: @Composable (UiState.Loading<T>) -> Unit) {
    if (this is UiState.Loading) {
        call(this)
    }
}

fun <T> UiState<T>.onError(call: (UiState.Error<T>) -> Unit) {
    if (this is UiState.Error) {
        call(this)
    }
}

@Composable
fun <T> UiState<T>.onErrorComposable(call: @Composable (UiState.Error<T>) -> Unit) {
    if (this is UiState.Error) {
        call(this)
    }
}

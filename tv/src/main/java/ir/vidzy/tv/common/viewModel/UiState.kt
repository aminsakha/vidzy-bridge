package ir.vidzy.tv.common.viewModel

import androidx.compose.runtime.Immutable

@Immutable
sealed interface UiState<out T> {
    val data: T?

    @Immutable
    data object NotLoaded : UiState<Nothing> {
        override val data = null
    }

    @Immutable
    data class Data<T>(override val data: T) : UiState<T>

    @Immutable
    data class Loading<T>(override val data: T? = null) : UiState<T>

    @Immutable
    data class Error<T>(val error: ir.vidzy.domain.base.Error, override val data: T? = null) :
        UiState<T>

    val isLoading: Boolean
        get() = this is Loading

    val isError: Boolean
        get() = this is Error

    val isData: Boolean
        get() = this is Data

    val isNotLoaded: Boolean
        get() = this is NotLoaded
}

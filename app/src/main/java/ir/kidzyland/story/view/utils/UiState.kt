package ir.kidzyland.story.view.utils

import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.view.utils.extension.toEvent

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()

    object NotLoading : UiState<Nothing>()

    data class Data<out T>(val data: T) : UiState<T>()

    data class Error(val error: ir.kidzyland.domain.base.Error) : UiState<Nothing>()

    // Helper functions for easier state handling
    fun isLoading(): Boolean = this is Loading

    fun isNotLoading(): Boolean = this is NotLoading

    fun isData(): Boolean = this is Data<*>

    fun isError(): Boolean = this is Error

    // Get data if available, null otherwise
    fun getDataOrNull(): T? =
        when (this) {
            is Data -> data
            else -> null
        }

    fun getErrorOrNull(): ir.kidzyland.domain.base.Error? =
        when (this) {
            is Error -> error
            else -> null
        }

    fun getErrorEventOrNull(): ErrorEvent? =
        when (this) {
            is Error -> error.toEvent()
            else -> null
        }
}

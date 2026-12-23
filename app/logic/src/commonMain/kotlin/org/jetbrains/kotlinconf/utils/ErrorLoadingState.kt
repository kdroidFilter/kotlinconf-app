package org.jetbrains.kotlinconf.utils

sealed class ErrorLoadingState<out T : Any> {
    data object Loading : ErrorLoadingState<Nothing>()
    data object Error : ErrorLoadingState<Nothing>()
    data class Content<T : Any>(val data: T) : ErrorLoadingState<T>()
}

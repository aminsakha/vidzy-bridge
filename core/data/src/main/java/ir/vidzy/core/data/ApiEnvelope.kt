package ir.vidzy.core.data

data class ApiEnvelope<T>(
    val hasError: Boolean,
    val message: String?,
    val result: T?,
)

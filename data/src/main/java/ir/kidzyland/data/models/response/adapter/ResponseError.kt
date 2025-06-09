package ir.kidzyland.data.models.response.adapter

import com.squareup.moshi.Json


data class ResponseError(
    private val message: String?
) {
    fun getErrorMessage(): String {
        return message ?: ""
    }
}
package ir.kidzyland.data.models.response.adapter

import com.squareup.moshi.Json


data class ResponseError(
    @Json(name = "messages")
    val messages: MutableList<Error>?
) {
    fun getJoinedErrorMessages(): String {
        var joinedErrorMessage = ""
        messages?.forEach { error ->
            joinedErrorMessage += error.message
            if (messages.last() != error)
                joinedErrorMessage += ", "
        }

        return joinedErrorMessage
    }
}

data class Error(
    @Json(name = "code")
    val code: Int,
    @Json(name = "severity")
    val Severity: Int,
    @Json(name = "message")
    val message: String
)
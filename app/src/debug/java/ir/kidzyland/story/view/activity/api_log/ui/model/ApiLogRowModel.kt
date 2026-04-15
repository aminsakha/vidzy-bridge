package ir.kidzyland.story.view.activity.api_log.ui.model

import ir.kidzyland.domain.models.ApiRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApiLogRowModel(
    val id: String,
    val isSuccessful: Boolean,
    val statusCode: Int,
    val method: String,
    val url: String,
    val time: String,
    val body: String?,
    val headerString: String,
    val response: ApiResponseModel,
)

data class ApiResponseModel(
    val statusCode: Int,
    val isSuccessful: Boolean,
    val body: String?,
    val error: String?,
    val headerString: String,
    val duration: Long,
)

fun ApiRequest.toApiLogRowModel(): ApiLogRowModel {
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return ApiLogRowModel(
        id = id,
        isSuccessful = responseCode in 200..299,
        statusCode = responseCode ?: 0,
        method = method,
        url = url,
        time = timeFormat.format(Date(timestamp)),
        body = requestBody,
        headerString = requestHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" },
        response =
            ApiResponseModel(
                statusCode = responseCode ?: 0,
                isSuccessful = responseCode in 200..299,
                body = responseBody,
                error = if (responseCode !in 200..299) responseBody else null,
                headerString =
                    responseHeaders?.entries?.joinToString("\n") { "${it.key}: ${it.value}" } ?: "",
                duration = duration ?: 0,
            ),
    )
}

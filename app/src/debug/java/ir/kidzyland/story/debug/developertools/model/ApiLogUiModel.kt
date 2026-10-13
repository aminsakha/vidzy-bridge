package ir.kidzyland.story.debug.developertools.model

import ir.kidzyland.domain.models.ApiRequest
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApiLogUiModel(
    val id: String,
    val url: String,
    val method: String,
    val statusCode: Int?,
    val time: String,
    val duration: Long?,
    val requestBody: String,
    val responseBody: String,
    val requestHeaders: String,
    val responseHeaders: String,
)

internal fun ApiRequest.toPresentation() = ApiLogUiModel(
    id = id, url = url, method = method, statusCode = responseCode,
    time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp)),
    duration = duration,
    requestBody = requestBody.orEmpty(),
    responseBody = responseBody.orEmpty(),
    requestHeaders = requestHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" },
    responseHeaders = responseHeaders?.entries?.joinToString("\n") { "${it.key}: ${it.value}" }.orEmpty(),
)

internal fun String.prettyPrintJson(): String = try {
    when (val json = JSONTokener(this).nextValue()) {
        is JSONObject -> json.toString(2)
        is JSONArray -> json.toString(2)
        else -> this
    }
} catch (_: Exception) {
    this
}

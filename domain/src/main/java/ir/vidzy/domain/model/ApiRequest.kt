package ir.vidzy.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ApiRequest(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val method: String,
    val headers: Map<String, String>,
    val body: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val response: ApiResponse,
) {
    val timeString = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(Date(timestamp))
    val headerString = headers.map { "${it.key}: ${it.value}" }.joinToString("\n")
}

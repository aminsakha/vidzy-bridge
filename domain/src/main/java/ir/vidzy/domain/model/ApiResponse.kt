package ir.vidzy.domain.model

data class ApiResponse(
    val statusCode: Int,
    val headers: Map<String, String>,
    val body: String?,
    val duration: Long,
    val isSuccessful: Boolean,
    val error: String? = null,
) {
    val headerString = headers.map { "${it.key}: ${it.value}" }.joinToString("\n")
}

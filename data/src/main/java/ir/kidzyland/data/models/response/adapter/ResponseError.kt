package ir.kidzyland.data.models.response.adapter

data class ResponseError(private val message: String?) {
    fun getErrorMessage(): String {
        return message ?: ""
    }
}

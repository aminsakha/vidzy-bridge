package ir.vidzy.data.model.response.adapter


data class ResponseErrorDto(
    private val message: String?
) {
    fun getErrorMessage(): String {
        return message ?: ""
    }
}
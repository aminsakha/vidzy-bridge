package ir.vidzy.data.model.response.adapter


data class ResponseError(
    private val message: String?
) {
    fun getErrorMessage(): String {
        return message ?: ""
    }
}
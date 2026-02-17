package ir.vidzy.data.model.response

data class RequestOTPDto(
    val keyId: String,
    val expires_in: Int
)

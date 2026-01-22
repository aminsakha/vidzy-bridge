package ir.kidzyland.data.models.response

data class GuestCreditResponse(
    val isSuccess: Boolean,
    val canPlay: Boolean,
    val listenCount: Int
)
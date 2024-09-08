package ir.kidzyland.data.models.response

data class CanPlayResponse(

    val isSuccess: Boolean,
    val canPlay: Boolean,
    val listenCount: Int
)
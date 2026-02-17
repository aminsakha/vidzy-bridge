package ir.vidzy.data.model.response

data class RefreshTokenDto(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String
)

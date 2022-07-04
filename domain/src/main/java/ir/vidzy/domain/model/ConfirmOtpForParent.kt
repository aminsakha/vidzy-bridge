package ir.vidzy.domain.model

data class ConfirmOtpForParent(
    val parentAccessToken : String ,
    val parentRefreshToken :String,
    val parentTokenId : String
)

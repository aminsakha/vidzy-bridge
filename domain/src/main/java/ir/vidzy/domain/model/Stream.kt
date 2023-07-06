package ir.vidzy.domain.model

data class Stream(
    val userToken: String,
    val videoHash: String,
    val defaultQuality: String,
    val link: String?,
    val advertisement: StreamAds?
    )
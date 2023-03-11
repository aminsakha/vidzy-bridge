package ir.vidzy.domain.model

data class Stream(
    val userToken: String,
    val videoHash: String,
    val defaultQuality: String,
    val consumeLink: String?,
    val produceLink: String?,
    val manifest: String?,
    val link: String?,
    val advertisement: Stream?
    )
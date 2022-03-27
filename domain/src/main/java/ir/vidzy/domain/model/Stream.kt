package ir.vidzy.domain.model

data class Stream(
    val consumeLink: String,
    val produceLink: String,
    val manifest: String,
)
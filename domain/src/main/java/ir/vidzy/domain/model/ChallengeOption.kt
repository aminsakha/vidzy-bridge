package ir.vidzy.domain.model

data class ChallengeOption(
    val id: Long,
    val title: String,
    val type: String,
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
)

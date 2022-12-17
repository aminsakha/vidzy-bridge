package ir.kidzyland.story.model

data class DependentUserModel(
    val avatar: String?,
    val nickname: String?,
    val privateInfo: Boolean,
    val ssoId: Long,
    val userId: String?,
    val username: String,
    var selected: Boolean? = false
)
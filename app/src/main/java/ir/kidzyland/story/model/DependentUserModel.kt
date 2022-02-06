package ir.kidzyland.story.model

data class DependentUserModel(
    val avatar: String,
    val nickname: String,
    val privateInfo: Boolean,
    val ssoId: Int,
    val userId: Int,
    val username: String,
    var selected: Boolean? = false
)
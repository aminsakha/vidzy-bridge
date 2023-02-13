package ir.kidzyland.domain.models

data class DependentUser(
    val avatar: String?,
    val nickname: String?,
    val privateInfo: Boolean,
    val ssoId: Int,
    val userId: Int?,
    val username: String
)
package ir.kidzyland.domain.models

data class Child(
    val avatar: String?,
    val nickname: String?,
    val image: String,
    val lastName: String,
    val name: String,
    val ssoId: Long,
    val type: String,
    val typeDesc: String,
    val userId: String?,
    val username: String
)
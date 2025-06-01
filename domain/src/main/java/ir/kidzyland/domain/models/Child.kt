package ir.kidzyland.domain.models

data class Child(
    val avatar: String?,
    val nickname: String?,
    val ssoId: Long,
    val userId: String?,
    val username: String,
    val age:Int,
    val gender:Int,
)
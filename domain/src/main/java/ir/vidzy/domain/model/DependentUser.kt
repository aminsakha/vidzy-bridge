package ir.vidzy.domain.model

data class DependentUser(
    val ssoId: Long,
    val username: String,
    val active: Boolean,
    val avatar: String? = null,
    val nickname: String? = null,
    val privateInfo: Boolean? = true,
    val userId: Int? = null,
)

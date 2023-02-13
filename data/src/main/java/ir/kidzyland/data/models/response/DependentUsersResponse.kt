package ir.kidzyland.data.models.response

data class DependentUsersResponse(
    val entities: List<DependentUserItem>,
)

data class DependentUserItem(
    val avatar: String?,
    val nickname: String?,
    val privateInfo: Boolean,
    val ssoId: Int,
    val userId: Int?,
    val username: String
)
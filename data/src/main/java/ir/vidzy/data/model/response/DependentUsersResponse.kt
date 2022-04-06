package ir.vidzy.data.model.response

data class DependentUsersResponse(
    val username: String,
    val ssoId: Long,
    val active : Boolean,
    val nickname: String?,
    val avatar: String?,
    val userId: Int?,
    val privateInfo: Boolean?,
)

data class DependentUserMetaDataResponse(
    val avatar: String?,
    val nickname: String?,
    val privateInfo: Boolean? = true,
    val userId: Int?,
)

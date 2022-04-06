package ir.vidzy.app.model


data class DependentUserModel(
    val ssoId: Long,
    val username: String,
    val active : Boolean,
    var selected: Boolean? = false,
    val avatar: String?,
    val nickname: String?,
    val privateInfo: Boolean? = true,
    val userId: Int?,
)
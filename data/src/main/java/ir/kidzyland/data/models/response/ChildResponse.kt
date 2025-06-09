package ir.kidzyland.data.models.response



data class ChildrenItem(
    val avatar: String?,
    val nickname: String?,
    val ssoId: Long,
    val userId: String?,
    val username: String,
    val age:Int?,
    val gender:Int,
)

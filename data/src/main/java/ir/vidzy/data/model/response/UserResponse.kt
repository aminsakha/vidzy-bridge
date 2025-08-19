package ir.vidzy.data.model.response

data class UserResponse(
    val ssoId: Long,
    val userId: Int?,
    val username: String,
    val age: Int?,
    val name: String?,
    val image: String?,
    val gender: Int?,
    val authorized: Boolean
)


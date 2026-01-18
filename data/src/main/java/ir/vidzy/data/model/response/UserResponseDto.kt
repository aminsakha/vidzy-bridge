package ir.vidzy.data.model.response

data class UserResponseDto(
    val ssoId: Long,
    val userId: Int?,
    val username: String,
    val age: Int?,
    val name: String?,
    val image: String?,
    val gender: Int?,
    val authorized: Boolean
)


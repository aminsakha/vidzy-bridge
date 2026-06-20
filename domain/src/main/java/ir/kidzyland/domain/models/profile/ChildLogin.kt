package ir.kidzyland.domain.models.profile

data class ChildLogin(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val age: Int,
    val gender: Int,
    val image: String,
    val name: String,
    val ssoId: String,
    val userId: String,
    val username: String,
)

fun ChildLogin.toUser(isAuthorized: Boolean, phoneNumber: String): User {
    return User(
        ssoId = ssoId.toLong(),
        username = username,
        name = name,
        age = age,
        avatar = image,
        gender = gender,
        isAuthorized = isAuthorized,
        userType = UserType.CHILD,
        phoneNumber = phoneNumber,
        isCached = false,
    )
}

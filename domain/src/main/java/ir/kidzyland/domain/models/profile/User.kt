package ir.kidzyland.domain.models.profile

enum class UserType {
    CHILD,
    PARENT,
}

data class User(
    val ssoId: Long,
    val username: String,
    var name: String? = null,
    var avatar: String? = null,
    var age: Int? = 1,
    var gender: Int?,
    val userType: UserType,
    val isAuthorized: Boolean,
    val phoneNumber: String?,
    val isCached: Boolean,
)

val User.isAuthorizedChild: Boolean
    get() = userType == UserType.CHILD && isAuthorized

val User.displayName: String
    get() = name?.takeIf(String::isNotBlank) ?: phoneNumber.orEmpty()

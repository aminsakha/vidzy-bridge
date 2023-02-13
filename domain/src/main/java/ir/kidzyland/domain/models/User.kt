package ir.kidzyland.domain.models

data class User(
    val userId: Long,
    val ssoId: String = "",
    val token: String = "",
    val username: String,
    val mobileNumber: String? = null,
    var nickName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    var picture: String? = null,
    var privateInfo : Boolean? = true,
    var age: Int? = 0
) {
    fun getFullName(): String {
        return if (!nickName.isNullOrEmpty()) {
            nickName!!
        } else if (firstName.isNullOrEmpty() && lastName.isNullOrEmpty()) {
            username
        } else {
            var temp = "کاربر جدید"
            if (firstName != null)
                temp = firstName

            if (lastName != null)
                temp += " $lastName"
            return temp
        }
    }
}

data class UserStatus(
    val status: BannedStatus,
    val bannedTime: Long,
    val username: String?,
    val avatar: String?,
)

enum class BannedStatus { Active, Temporarily, Permanent }
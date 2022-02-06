package ir.kidzyland.story.model


data class UserModel(
    val userId: Long,
    var fullName: String,
    var avatar: String?,
    var age: Int
) {
    fun isGuest(): Boolean = userId == 0L
}

data class UserStatusModel(
    // in seconds
    val bannedTime: Long,
    val username: String?,
    val avatar: String?,
)
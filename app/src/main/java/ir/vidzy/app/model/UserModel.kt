package ir.vidzy.app.model

data class UserModel(
    val userId: Long,
    var fullName: String,
    var avatar: String?,
    var age: Int
) {
    fun isGuest(): Boolean = userId == 0L
}
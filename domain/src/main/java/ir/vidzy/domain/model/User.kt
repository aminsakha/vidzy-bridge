package ir.vidzy.domain.model

data class User(
    val userId: Long,
    val token: String,
    val username: String,
    var nickName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    var avatar: String? = null,
    var age: Int = 1
) {
    fun getDisplayName(): String? {
        return if (!nickName.isNullOrBlank()) {
            nickName!!
        } else if (firstName.isNullOrEmpty() && lastName.isNullOrEmpty()) {
            username
        } else {
            var temp = ""
            if (firstName != null)
                temp = firstName

            if (lastName != null)
                temp += " $lastName"

            return if (temp.isNotBlank())
                temp
            else
                null

        }
    }
}
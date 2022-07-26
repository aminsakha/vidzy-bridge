package ir.kidzyland.data.models.body

data class CreateChildBody(
    val idToken: String,
    val keyId: String,
    val deviceId: String,
    val nickname: String,
    val avatar: String?,
    val age: Int = 0,
    val gender: Int = 0
)
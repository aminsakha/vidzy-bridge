package ir.kidzyland.data.models.body

data class CreateChildBody(
    val mobile: String,
    val deviceId: String,
    val parentSsoId: String,
    val keyId: String,
    val age: Int,
    val nickname: String,
    val avatar: String?,
    val gender: Int
)
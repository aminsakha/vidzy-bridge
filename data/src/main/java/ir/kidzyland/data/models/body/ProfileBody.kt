package ir.kidzyland.data.models.body


data class UpdateMetaDataBody(
    val age: Int = 1,
    val nickname: String?,
    val avatar: String?,
    val gender: Int = 1
)
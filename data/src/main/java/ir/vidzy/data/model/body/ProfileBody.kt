package ir.vidzy.data.model.body


data class UpdateMetaDataBody(
    val age: Int,
    val nickname: String?,
    val avatar: String?,
    val gender: Int = 1
)
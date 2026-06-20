package ir.kidzyland.data.models.response

data class ProfileMetaDataDTO(
    val age: Int = 1,
    val image: String?,
    val name: String?,
    val gender: Int?,
    val ssoId: String,
    val authorized: Boolean,
    val isChild: Boolean,
)

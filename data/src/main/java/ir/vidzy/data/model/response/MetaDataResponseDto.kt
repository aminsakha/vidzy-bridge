package ir.vidzy.data.model.response



data class MetaDataResponseDto(
    val age: Int = 1,
    val image: String?,
    val name: String?,
    val gender: Int?,
    val ssoId: String,
    val authorized: Boolean,
    val isChild: Boolean
)
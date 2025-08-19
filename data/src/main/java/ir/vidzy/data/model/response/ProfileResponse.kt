package ir.vidzy.data.model.response


data class ProfileResponse(val entity: Profile)

data class Profile(
    val userId: Long,
    val ssoId: String,
    val username: String,
    val firstName: String?,
    val lastName: String?,
    val nickName: String?,
    val gender: String?,
    val profileImage: String?,
    val email: String?,
    val phoneNumber: String?,
    private val birthDate: String?
) {
    val age: Int = 1
}

data class MetaDataResponse(
    val age: Int = 1,
    val image: String?,
    val name: String?,
    val gender: Int?,
    val ssoId:String,
    val authorized : Boolean
)
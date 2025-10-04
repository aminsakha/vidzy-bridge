package ir.kidzyland.data.models.response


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
    val phoneNumber: String?
) {
    val age: Int = 0
}

data class MetaDataResponse(val entity: ProfileMetaData?, val hasError: Boolean, val message: String)

data class ProfileMetaData(
    val age: Int = 1,
    val image: String?,
    val name: String?,
    val gender: Int?,
    val ssoId: String,
    val authorized: Boolean,
    val isChild: Boolean
)

data class AnotherUserMetadata(
    val entity: AnotherUserProfile,
)

data class AnotherUserProfile(
    val age: Int?,
    val avatar: String?,
    val gender: Int?,
    val id: String?,
    val nickname: String?,
    val privateInfo: Boolean,
    val ssoId: String,
    val userId: String,
    val relationState: Int
)
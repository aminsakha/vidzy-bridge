package ir.vidzy.tv.profile.components.model

import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

data class ProfileDetailModel(
    val ssoId: Long,
    val avatar: String?,
    val name: String?,
    val age: Int?,
    val userType: UserType,
    val isAuthorized: Boolean,
) {
    fun isParentLoggedIn() = userType == UserType.PARENT

    fun isChildLoggedIn() = userType == UserType.CHILD
}

fun User.toProfileDetailModel(): ProfileDetailModel =
    ProfileDetailModel(
        ssoId = ssoId,
        avatar = avatar,
        name = name,
        age = age,
        userType = userType,
        isAuthorized = isAuthorized,
    )

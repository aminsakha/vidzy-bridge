package ir.kidzyland.story.model.profile

import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType


data class UserUiModel(
    val ssoId: Long,
    var name: String?,
    var avatar: String?,
    var age: Int?,
    val userType: UserType,
    val isAuthorized: Boolean,
    val phoneNumber: String?,
) {

    fun isParentLoggedIn() = userType == UserType.PARENT

    fun isChildLoggedIn() = userType == UserType.CHILD
}

fun User.toPresentation(): UserUiModel {
    return UserUiModel(
        ssoId = ssoId,
        name = name,
        avatar = avatar,
        age = age,
        userType = userType,
        isAuthorized = isAuthorized,
        phoneNumber = phoneNumber
    )
}

package ir.vidzy.app.model

import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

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
        phoneNumber = phoneNumber,
    )
}

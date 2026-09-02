package ir.vidzy.tv.common.model

import ir.vidzy.domain.model.UserType

data class UserModel(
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

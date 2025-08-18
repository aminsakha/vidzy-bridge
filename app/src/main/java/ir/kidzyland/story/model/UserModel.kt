package ir.kidzyland.story.model

import ir.kidzyland.domain.models.UserType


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
package ir.kidzyland.data.models.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import ir.kidzyland.domain.models.auth.VerifyOtpForParent
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType

@Entity(tableName = "UserEntity")
class UserEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "username")
    val username: String,
    @ColumnInfo(name = "name")
    var name: String?,
    @ColumnInfo(name = "image")
    var image: String?,
    @ColumnInfo(name = "age")
    var age: Int = 0,
    @ColumnInfo(name = "gender")
    var gender: Int = 0,
    @ColumnInfo(name = "isAuthorized")
    var isAuthorized: Boolean? = false,
    @ColumnInfo(name = "isChild")
    var isChild: Boolean? = true,
    @ColumnInfo(name = "phoneNumber")
    var phoneNumber: String?
)

internal fun UserEntity.toDomain(isCached: Boolean): User {
    return User(
        ssoId = id,
        username = username,
        avatar = image,
        age = age,
        gender = gender,
        name = name,
        userType = if (isChild == true) UserType.CHILD else UserType.PARENT,
        isAuthorized = isAuthorized ?: false,
        phoneNumber = phoneNumber,
        isCached = isCached
    )
}

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = ssoId,
        username = username,
        name = name,
        age = age ?: 0,
        gender = gender ?: 0,
        image = avatar,
        isAuthorized = isAuthorized,
        isChild = userType == UserType.CHILD,
        phoneNumber = phoneNumber
    )
}

internal fun VerifyOtpForParent.toEntity(mobileNumber: String?): UserEntity {
    return UserEntity(
        id = ssoId.toLong(),
        username = username,
        name = firstname + lastname,
        image = picture,
        age = 0,
        gender = 0,
        isAuthorized = false,
        isChild = false,
        phoneNumber = mobileNumber
    )
}

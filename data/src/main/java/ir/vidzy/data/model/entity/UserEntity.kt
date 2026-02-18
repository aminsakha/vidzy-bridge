package ir.vidzy.data.model.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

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
        name = name,
        avatar = image,
        age = age,
        gender = gender,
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
        image = avatar,
        age = age ?: 0,
        gender = gender ?: 0,
        isAuthorized = isAuthorized,
        isChild = userType == UserType.CHILD,
        phoneNumber = phoneNumber
    )
}

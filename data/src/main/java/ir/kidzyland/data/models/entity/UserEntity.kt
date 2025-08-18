package ir.kidzyland.data.models.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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
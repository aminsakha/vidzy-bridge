package ir.vidzy.data.model.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "UserEntity")
class UserEntity (
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "token")
    val token: String,
    @ColumnInfo(name = "username")
    val username: String,
    @ColumnInfo(name = "nick_name")
    var nickName: String?,
    @ColumnInfo(name = "first_name")
    var firstName: String?,
    @ColumnInfo(name = "last_name")
    var lastName: String?,
    @ColumnInfo(name = "picture")
    var avatar: String?,
    @ColumnInfo(name = "age")
    var age: Int = 0
)
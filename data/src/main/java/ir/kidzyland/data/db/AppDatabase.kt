package ir.kidzyland.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity


@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO


}
package ir.vidzy.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.model.entity.UserEntity


@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

}
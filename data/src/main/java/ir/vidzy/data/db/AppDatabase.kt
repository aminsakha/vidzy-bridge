package ir.vidzy.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.db.dao.VideoDAO
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.VideoEntity
import ir.vidzy.data.model.entity.convertoers.Converter


@Database(
    entities = [UserEntity::class, FavEntity::class ,VideoEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO

    abstract fun videoDAO(): VideoDAO


}
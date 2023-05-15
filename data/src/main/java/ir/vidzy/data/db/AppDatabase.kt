package ir.vidzy.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.db.dao.VideoDAO
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.VideoEntity
import ir.vidzy.data.model.entity.convertoers.Converter


@Database(
    entities = [UserEntity::class, FavEntity::class, VideoEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converter::class)
abstract class AppDatabase : RoomDatabase() {


    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO

    abstract fun videoDAO(): VideoDAO

    companion object{

        val MIGRATION_1_2 :Migration= object : Migration(1,2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE VideoEntity (id INTEGER, PRIMARY KEY(id))")
            }
        }
    }

}
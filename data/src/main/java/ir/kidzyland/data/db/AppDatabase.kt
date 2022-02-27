package ir.kidzyland.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.FavEntity
import ir.kidzyland.data.models.entity.UserEntity


@Database(
    entities = [UserEntity::class, FavEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO


    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE FavEntity (postId INTEGER NOT NULL, PRIMARY KEY(postId))")
            }
        }
    }


}
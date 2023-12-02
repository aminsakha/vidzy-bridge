package ir.vidzy.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.convertoers.Converter


@Database(
    entities = [UserEntity::class, FavEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converter::class)
abstract class AppDatabase : RoomDatabase() {


    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO

    companion object {

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE VideoEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL,'postId' INTEGER NOT NULL,'name' TEXT NOT NULL,'description' TEXT," +
                            "'hasSubscription' INTEGER NOT NULL,'thumbnail' TEXT,'videoHash' TEXT,'downloadState' INTEGER NOT NULL,'downloadedBytes' INTEGER NOT NULL,'size' INTEGER NOT NULL,'downloadLink' TEXT,'phoneNumber' TEXT, PRIMARY KEY(id))"
                )
                database.execSQL("CREATE UNIQUE INDEX index_VideoEntity_entityId ON VideoEntity (entityId)")
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP TABLE VideoEntity")
            }
        }
    }

}
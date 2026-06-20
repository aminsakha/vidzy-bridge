package ir.vidzy.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.vidzy.data.db.dao.*
import ir.vidzy.data.model.entity.*

@Database(
    entities = [UserEntity::class, FavEntity::class, BannerEntity::class],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO

    abstract fun bannerDAO(): BannerDAO

    companion object {
        val MIGRATION_1_2: Migration =
            object : Migration(1, 2) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE VideoEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL,'postId' INTEGER NOT NULL,'name' TEXT NOT NULL,'description' TEXT," +
                            "'hasSubscription' INTEGER NOT NULL,'thumbnail' TEXT,'videoHash' TEXT,'downloadState' INTEGER NOT NULL,'downloadedBytes' INTEGER NOT NULL,'size' INTEGER NOT NULL,'downloadLink' TEXT,'phoneNumber' TEXT, PRIMARY KEY(id))"
                    )
                    database.execSQL(
                        "CREATE UNIQUE INDEX index_VideoEntity_entityId ON VideoEntity (entityId)"
                    )
                }
            }

        val MIGRATION_2_3: Migration =
            object : Migration(2, 3) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("DROP TABLE VideoEntity")
                }
            }

        val MIGRATION_3_4 =
            object : Migration(3, 4) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    // 1. Rename old table
                    database.execSQL("ALTER TABLE UserEntity RENAME TO UserEntity_old")

                    // 2. Create new table with updated schema
                    database.execSQL(
                        """
                        CREATE TABLE UserEntity (
                            id INTEGER PRIMARY KEY NOT NULL,
                            username TEXT NOT NULL,
                            name TEXT,
                            image TEXT,
                            age INTEGER NOT NULL DEFAULT 0,
                            gender INTEGER NOT NULL DEFAULT 0,
                            isAuthorized INTEGER,
                            isChild INTEGER,
                            phoneNumber TEXT
                        )
                        """
                            .trimIndent()
                    )

                    // 3. Copy data from old table to new table
                    database.execSQL(
                        """
                        INSERT INTO UserEntity (id, username, name, image, age)
                        SELECT id, username, 
                               -- combine firstName + lastName as "name", fallback to nickName if needed
                               CASE 
                                   WHEN first_name IS NOT NULL AND last_name IS NOT NULL THEN first_name || ' ' || last_name
                                   WHEN nick_name IS NOT NULL THEN nick_name
                                   ELSE username
                               END AS name,
                               picture AS image,
                               age
                        FROM UserEntity_old
                        """
                            .trimIndent()
                    )

                    // 4. Drop old table
                    database.execSQL("DROP TABLE UserEntity_old")
                }
            }

        val MIGRATION_4_5 =
            object : Migration(4, 5) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS BannerEntity (" +
                            "id TEXT NOT NULL, " +
                            "entityId INTEGER, " +
                            "postId INTEGER, " +
                            "name TEXT, " +
                            "description TEXT, " +
                            "orderValue TEXT, " +
                            "bannerType TEXT, " +
                            "desktopImage TEXT, " +
                            "mobileImage TEXT, " +
                            "link TEXT, " +
                            "jsonAnimation TEXT, " +
                            "videoHash TEXT, " +
                            "PRIMARY KEY(id)" +
                            ")"
                    )
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_BannerEntity_bannerType_orderValue " +
                            "ON BannerEntity (bannerType, orderValue)"
                    )
                }
            }
    }
}

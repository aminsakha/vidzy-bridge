package ir.kidzyland.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.util.ImageGalleryConvertor

@Database(entities = [UserEntity::class], version = 13, exportSchema = false)
@TypeConverters(ImageGalleryConvertor::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

    companion object {
        val MIGRATION_1_2: Migration =
            object : Migration(1, 2) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE FavEntity (postId INTEGER NOT NULL, PRIMARY KEY(postId))"
                    )
                }
            }

        val MIGRATION_2_3: Migration =
            object : Migration(2, 3) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE  StoryEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL, 'has_subscription' INTEGER, 'audio_title' TEXT, 'cover_image' TEXT, 'narrators' TEXT, 'persian_name' TEXT, preview_image TEXT, 'is_faved' INTEGER, 'category' TEXT, PRIMARY KEY(id))"
                    )
                }
            }

        val MIGRATION_3_4: Migration =
            object : Migration(3, 4) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE  DownloadStoryEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL,'postId' INTEGER,  'has_subscription' INTEGER," +
                            " 'audio_file' TEXT,'audio_title' TEXT, 'cover_image' TEXT, 'display_mode' TEXT,'story_collection_id' INTEGER, " +
                            "'narrators' TEXT, 'persian_name' TEXT, preview_image TEXT, 'is_faved' INTEGER, 'category' TEXT, 'text' TEXT,'episode' TEXT," +
                            "'downloadState' INTEGER  NOT NULL,'downloadedBytes' INTEGER NOT NULL,PRIMARY KEY(id))"
                    )
                }
            }

        val MIGRATION_4_5: Migration =
            object : Migration(4, 5) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN aboutStory TEXT")
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN author TEXT")
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN editor TEXT ")
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN translator TEXT")
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN illustrator TEXT")
                    database.execSQL(
                        "ALTER TABLE DownloadStoryEntity ADD COLUMN soundDesigner TEXT"
                    )
                }
            }

        val MIGRATION_5_6: Migration =
            object : Migration(5, 6) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "ALTER TABLE DownloadStoryEntity ADD COLUMN imagesGallery TEXT"
                    )
                    database.execSQL(
                        "ALTER TABLE DownloadStoryEntity ADD COLUMN imagesGalleryTimes TEXT"
                    )
                }
            }

        val MIGRATION_6_7: Migration =
            object : Migration(6, 7) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN size INTEGER")
                }
            }

        val MIGRATION_7_8: Migration =
            object : Migration(7, 8) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN downloadLink TEXT")
                }
            }

        val MIGRATION_8_9: Migration =
            object : Migration(8, 9) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN submitted INTEGER")
                }
            }

        val MIGRATION_9_10 =
            object : Migration(9, 10) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    // 1. Rename original table
                    database.execSQL("ALTER TABLE UserEntity RENAME TO UserEntity_old")

                    // 2. Create new table (Room will validate schema)
                    database.execSQL(
                        """
            CREATE TABLE IF NOT EXISTS `UserEntity` (
                `id` INTEGER NOT NULL PRIMARY KEY,
                `username` TEXT NOT NULL,
                `name` TEXT,
                `image` TEXT,
                `age` INTEGER NOT NULL DEFAULT 0,
                `gender` INTEGER NOT NULL DEFAULT 0,
                `isAuthorized` INTEGER,
                `isChild` INTEGER,
                `phoneNumber` TEXT
            )
        """
                            .trimIndent()
                    )

                    // 3. Copy and transform data
                    database.execSQL(
                        """
            INSERT INTO UserEntity (
                id, 
                username, 
                name, 
                image, 
                age, 
                gender, 
                isAuthorized, 
                isChild, 
                phoneNumber
            )
            SELECT 
                id, 
                username, 
                COALESCE(first_name || ' ' || last_name, nick_name) AS name,
                picture AS image, 
                age,
                0 AS gender,          -- default for new INT column
                0 AS isAuthorized,     -- default for new Boolean (false)
                1 AS isChild,          -- default for new Boolean (true)
                NULL AS phoneNumber   -- default for new NULLable column
            FROM UserEntity_old
        """
                            .trimIndent()
                    )

                    // 4. Drop backup table
                    database.execSQL("DROP TABLE UserEntity_old")
                }
            }

        val MIGRATION_10_11 =
            object : Migration(10, 11) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    // Drop the StoryEntity table if it exists
                    database.execSQL("DROP TABLE IF EXISTS StoryEntity")
                }
            }

        val MIGRATION_11_12 =
            object : Migration(11, 12) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("DROP TABLE IF EXISTS DownloadStoryEntity")
                }
            }

        val MIGRATION_12_13 =
            object : Migration(12, 13) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("DROP TABLE IF EXISTS FavEntity")
                }
            }
    }
}

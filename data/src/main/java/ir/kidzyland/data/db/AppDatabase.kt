package ir.kidzyland.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.kidzyland.data.db.dao.DownloadStoryDAO
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.data.models.entity.FavEntity
import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.util.ImageGalleryConvertor


@Database(
    entities = [UserEntity::class, FavEntity::class, StoryEntity::class, DownloadStoryEntity::class],
    version = 9,
    exportSchema = false
)

@TypeConverters(ImageGalleryConvertor::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO

    abstract fun favDAO(): FavDAO

    abstract fun storyDAO(): StoryDAO

    abstract fun offlineStoryDAO(): DownloadStoryDAO


    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE FavEntity (postId INTEGER NOT NULL, PRIMARY KEY(postId))")
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE  StoryEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL, 'has_subscription' INTEGER, 'audio_title' TEXT, 'cover_image' TEXT, 'narrators' TEXT, 'persian_name' TEXT, preview_image TEXT, 'is_faved' INTEGER, 'category' TEXT, PRIMARY KEY(id))")
            }

        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE  DownloadStoryEntity (id INTEGER NOT NULL, entityId INTEGER NOT NULL,'postId' INTEGER,  'has_subscription' INTEGER," +
                            " 'audio_file' TEXT,'audio_title' TEXT, 'cover_image' TEXT, 'display_mode' TEXT,'story_collection_id' INTEGER, " +
                            "'narrators' TEXT, 'persian_name' TEXT, preview_image TEXT, 'is_faved' INTEGER, 'category' TEXT, 'text' TEXT,'episode' TEXT," +
                            "'downloadState' INTEGER  NOT NULL,'downloadedBytes' INTEGER NOT NULL,PRIMARY KEY(id))"
                )
            }
        }

        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN aboutStory TEXT")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN author TEXT")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN editor TEXT ")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN translator TEXT")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN illustrator TEXT")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN soundDesigner TEXT")
            }
        }

        val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN imagesGallery TEXT")
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN imagesGalleryTimes TEXT")
            }
        }

        val MIGRATION_6_7: Migration = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN size INTEGER")
            }
        }

        val MIGRATION_7_8: Migration = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN downloadLink TEXT")
            }
        }

        val MIGRATION_8_9: Migration = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE DownloadStoryEntity ADD COLUMN submitted INTEGER")
            }
        }
    }
}

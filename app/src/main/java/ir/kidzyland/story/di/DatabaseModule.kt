package ir.kidzyland.story.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.db.AppDatabase
import ir.kidzyland.data.db.dao.DownloadStoryDAO
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.db.dao.UserDAO
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "story.db"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .addMigrations(AppDatabase.MIGRATION_3_4)
            .addMigrations(AppDatabase.MIGRATION_4_5)
            .addMigrations(AppDatabase.MIGRATION_5_6)
            .addMigrations(AppDatabase.MIGRATION_6_7)
            .addMigrations(AppDatabase.MIGRATION_7_8)
            .addMigrations(AppDatabase.MIGRATION_8_9)
            .addMigrations(AppDatabase.MIGRATION_9_10)
            .build()
    }

    @Provides
    fun provideUserDao(appDatabase: AppDatabase): UserDAO {
        return appDatabase.userDAO()
    }

    @Provides
    fun provideFavDao(appDatabase: AppDatabase): FavDAO {
        return appDatabase.favDAO()
    }

    @Provides
    fun provideStoryDao(appDatabase: AppDatabase): StoryDAO {
        return appDatabase.storyDAO()
    }

    @Provides
    fun provideDownloadStoryDao(appDatabase: AppDatabase): DownloadStoryDAO {
        return appDatabase.offlineStoryDAO()
    }
}
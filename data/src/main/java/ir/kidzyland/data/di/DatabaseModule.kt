package ir.kidzyland.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.db.AppDatabase
import ir.kidzyland.data.db.dao.FavDAO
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
            .addMigrations(AppDatabase.Companion.MIGRATION_1_2)
            .addMigrations(AppDatabase.Companion.MIGRATION_2_3)
            .addMigrations(AppDatabase.Companion.MIGRATION_3_4)
            .addMigrations(AppDatabase.Companion.MIGRATION_4_5)
            .addMigrations(AppDatabase.Companion.MIGRATION_5_6)
            .addMigrations(AppDatabase.Companion.MIGRATION_6_7)
            .addMigrations(AppDatabase.Companion.MIGRATION_7_8)
            .addMigrations(AppDatabase.Companion.MIGRATION_8_9)
            .addMigrations(AppDatabase.Companion.MIGRATION_9_10)
            .addMigrations(AppDatabase.Companion.MIGRATION_10_11)
            .addMigrations(AppDatabase.Companion.MIGRATION_11_12)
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
}

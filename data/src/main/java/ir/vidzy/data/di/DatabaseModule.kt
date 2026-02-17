package ir.vidzy.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.db.AppDatabase
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_1_2
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_2_3
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_3_4
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_4_5
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_5_6
import ir.vidzy.data.db.AppDatabase.Companion.MIGRATION_6_7
import ir.vidzy.data.db.dao.*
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
            "vidzy.db"
        )
            .addMigrations(MIGRATION_1_2)
            .addMigrations(MIGRATION_2_3)
            .addMigrations(MIGRATION_3_4)
            .addMigrations(MIGRATION_4_5)
            .addMigrations(MIGRATION_5_6)
            .addMigrations(MIGRATION_6_7)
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
    fun provideBannerDao(appDatabase: AppDatabase): BannerDAO {
        return appDatabase.bannerDAO()
    }
}

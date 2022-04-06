package ir.vidzy.app.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ApplicationComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.vidzy.data.db.AppDatabase
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import javax.inject.Singleton


@Module
@InstallIn(ApplicationComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "vidzy.db"
        )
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
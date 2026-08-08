package ir.vidzy.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.api.HomeApiService
import ir.vidzy.data.repository.HomeRepository
import ir.vidzy.domain.repository.IHomeRepository
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class HomeModule {
    @Binds
    @Singleton
    abstract fun bindHomeRepository(homeRepository: HomeRepository): IHomeRepository

    companion object {
        @Provides
        @Singleton
        fun provideHomeApiService(@CommonRetrofit retrofit: Retrofit): HomeApiService =
            retrofit.create(HomeApiService::class.java)
    }
}

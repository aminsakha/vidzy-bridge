package ir.vidzy.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.util.ApiMonitorInterceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DevLogModule {
    @Provides
    @Singleton
    fun provideApiMonitorInterceptor(): ApiMonitorInterceptor = ApiMonitorInterceptor()
}

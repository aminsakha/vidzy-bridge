package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.datasource.remote.SubscriptionRemoteDataSource

@Module
@InstallIn(ActivityComponent::class)
class SubscriptionModule {

    @Provides
    fun provideSubscriptionDataSource(
        subscriptionApiService: SubscriptionApiService
    ) = SubscriptionRemoteDataSource(subscriptionApiService)
}
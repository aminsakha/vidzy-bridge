package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.app.view.widget.BuySubscription
import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.source.SubscriptionDataSource
import ir.vidzy.domain.repository.ISubscriptionRepository
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class SubscriptionBindingModule {
    @Binds
    abstract fun bindSubscriptionRepository(subscriptionRepository: SubscriptionRepository): ISubscriptionRepository
}


@Module
@InstallIn(ActivityComponent::class)
class SubscriptionModule {

    @Provides
    fun provideSubscriptionUseCase(subscriptionRepository: SubscriptionRepository) =
        SubscriptionRepositoryUseCase(subscriptionRepository)

    @Provides
    fun provideSubscriptionDataSource(
        subscriptionApiService: SubscriptionApiService,
        vidzyPreferences: VidzyPreferences
    ) = SubscriptionDataSource(subscriptionApiService, vidzyPreferences)

    @Provides
    fun provideBuySubscription(
        subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
    ) = BuySubscription(subscriptionRepositoryUseCase)

}
package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.market.BuySubscription

@Module
@InstallIn(ViewModelComponent::class)
abstract class MarketModule {

    @Binds
    @ViewModelScoped
    abstract fun bindBuySubscription(
        buySubscriptionImpl: BuySubscription
    ): IBuySubscription
}

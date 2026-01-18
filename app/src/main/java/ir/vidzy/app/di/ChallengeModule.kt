package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.ChallengeApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.ChallengeRepository
import ir.vidzy.data.source.ChallengeDataSource
import ir.vidzy.domain.repository.IChallengeRepository

@InstallIn(ViewModelComponent::class)
@Module
abstract class ChallengeBindingModule {

    @Binds
    abstract fun bindChallengeRepository(repository: ChallengeRepository): IChallengeRepository

}

@InstallIn(ActivityComponent::class)
@Module
class ChallengeModule {


    @Provides
    fun provideChallengeDataSource(
        apiService: ChallengeApiService,
        preferences: VidzyPreferences
    ): ChallengeDataSource =
        ChallengeDataSource(challengeApiService = apiService, preferences = preferences)

}
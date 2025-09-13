package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.CampaignApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.CampaignRepository
import ir.kidzyland.data.source.CampaignDataSource
import ir.kidzyland.domain.repositories.ICampaignRepository
import ir.kidzyland.domain.usecases.CampaignRepositoryUseCases


@Module
@InstallIn(ViewModelComponent::class)
abstract class CampaignBindingModule {

    @Binds
    abstract fun bindCampaignRepository(campaignRepository: CampaignRepository): ICampaignRepository

}

@Module
@InstallIn(ActivityComponent::class)
class CampaignModule {

    @Provides
    fun provideCampaignRepositoryUseCase(campaignRepository: CampaignRepository) =
        CampaignRepositoryUseCases(campaignRepository)

    @Provides
    fun provideCampaignDataSource(
        campaignApiService: CampaignApiService,
        storyApiService: StoryApiService,
        storyPreferences: StoryPreferences
    ) = CampaignDataSource(campaignApiService, storyApiService, storyPreferences)

}
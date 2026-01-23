package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.ChallengeRepository
import ir.kidzyland.data.source.ChallengeDataSource
import ir.kidzyland.domain.repositories.IChallengeRepository
import ir.kidzyland.domain.usecases.UploadFileToPodSpaceUseCase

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
        preferences: StoryPreferences,
        uploadFileToPodSpaceUseCase: UploadFileToPodSpaceUseCase
    ): ChallengeDataSource =
        ChallengeDataSource(
            challengeApiService = apiService,
            storyPreferences = preferences,
            uploadFileToPodSpaceUseCase = uploadFileToPodSpaceUseCase
        )

}
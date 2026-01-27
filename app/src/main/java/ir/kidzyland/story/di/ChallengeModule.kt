package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.repositories.ChallengeRepository
import ir.kidzyland.data.source.remote.ChallengeRemoteDataSource
import ir.kidzyland.domain.repositories.IChallengeRepository
import ir.kidzyland.domain.usecases.upload.UploadFileToPodSpaceUseCase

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
    fun provideChallengeRemoteDataSource(
        apiService: ChallengeApiService,
        uploadFileToPodSpaceUseCase: UploadFileToPodSpaceUseCase
    ): ChallengeRemoteDataSource =
        ChallengeRemoteDataSource(
            challengeApiService = apiService,
            uploadFileToPodSpaceUseCase = uploadFileToPodSpaceUseCase
        )

}

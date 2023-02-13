package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.UpdateRepository
import ir.kidzyland.data.source.UpdateDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.repositories.IUpdateRepository
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases


@Module
@InstallIn(ViewModelComponent::class)
abstract class UpdateBindingModule {

    @Binds
    abstract fun bindUpdateRepository(updateRepository: UpdateRepository): IUpdateRepository

}

@Module
@InstallIn(ActivityComponent::class)
class UpdateModule {

    @Provides
    fun provideUpdateRepositoryUseCase(updateRepository: UpdateRepository) =
        UpdateRepositoryUseCases(updateRepository)

    @Provides
    fun provideUpdateDataSource(
        storyPreferences: StoryPreferences,
        updateApiService: UpdateApiService,
        cacher: Cacher
    ) = UpdateDataSource(storyPreferences, updateApiService, cacher)

}
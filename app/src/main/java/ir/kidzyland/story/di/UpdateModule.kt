package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.repositories.UpdateRepository
import ir.kidzyland.data.source.remote.UpdateRemoteDataSource
import ir.kidzyland.domain.repositories.IUpdateRepository


@Module
@InstallIn(ViewModelComponent::class)
abstract class UpdateBindingModule {

    @Binds
    abstract fun bindUpdateRepository(updateRepository: UpdateRepository): IUpdateRepository

}

@Module
@InstallIn(SingletonComponent::class)
class UpdateModule {

    @Provides
    fun provideUpdateRemoteDataSource(
        updateApiService: UpdateApiService
    ) = UpdateRemoteDataSource(updateApiService)

}

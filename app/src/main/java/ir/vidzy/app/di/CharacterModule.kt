package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.CharacterRepository
import ir.vidzy.data.source.CharacterDataSource
import ir.vidzy.domain.repository.ICharacterRepository
import ir.vidzy.domain.usecase.CharacterRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class CharacterBindingModule {

    @Binds
    abstract fun bindCharacterRepository(serialRepository: CharacterRepository): ICharacterRepository

}

@Module
@InstallIn(ActivityComponent::class)
class CharacterModule {

    @Provides
    fun provideCharacterRepositoryUseCase(characterRepository: CharacterRepository) =
        CharacterRepositoryUseCase(characterRepository)

    @Provides
    fun provideCharacterDataSource(
        characterApiService: CharacterApiService,
        vidzyPreferences: VidzyPreferences
    ) = CharacterDataSource(characterApiService, vidzyPreferences)

}
package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.repository.CharacterRepository
import ir.vidzy.data.source.CharacterDataSource
import ir.vidzy.domain.usecase.character.GetCharacterDataListUseCase
import ir.vidzy.domain.usecase.character.GetCollectionCharacterUseCase

@Module
@InstallIn(ActivityComponent::class)
class CharacterModule {

    @Provides
    fun provideCharacterRepositoryUseCase(characterRepository: CharacterRepository) =
        GetCollectionCharacterUseCase(characterRepository)

    @Provides
    fun provideGetCharacterDataListUseCase(characterRepository: CharacterRepository) =
        GetCharacterDataListUseCase(characterRepository)

    @Provides
    fun provideCharacterDataSource(
        characterApiService: CharacterApiService,
    ) = CharacterDataSource(characterApiService)

}

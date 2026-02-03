package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.datasource.remote.CharacterRemoteDataSource

@Module
@InstallIn(ActivityComponent::class)
class CharacterModule {

    @Provides
    fun provideCharacterRemoteDataSource(
        characterApiService: CharacterApiService,
    ) = CharacterRemoteDataSource(characterApiService)

}

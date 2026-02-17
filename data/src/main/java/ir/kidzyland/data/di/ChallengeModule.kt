package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.repositories.ChallengeRepository
import ir.kidzyland.domain.repositories.IChallengeRepository

@InstallIn(ViewModelComponent::class)
@Module
abstract class ChallengeBindingModule {

    @Binds
    abstract fun bindChallengeRepository(repository: ChallengeRepository): IChallengeRepository

}

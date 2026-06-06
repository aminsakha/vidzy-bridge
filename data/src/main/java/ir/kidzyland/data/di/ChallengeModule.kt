package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.ChallengeRepository
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class ChallengeBindingModule {
    @Binds
    @Singleton
    abstract fun bindChallengeRepository(repository: ChallengeRepository): IChallengeRepository
}

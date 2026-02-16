package ir.vidzy.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.repository.ChallengeRepository
import ir.vidzy.domain.repository.IChallengeRepository

@InstallIn(ViewModelComponent::class)
@Module
abstract class ChallengeBindingModule {

    @Binds
    abstract fun bindChallengeRepository(repository: ChallengeRepository): IChallengeRepository

}

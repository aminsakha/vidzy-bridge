package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.ProfileRepository
import ir.kidzyland.domain.repositories.IProfileRepository


@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileBindingModule {

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository): IProfileRepository
}

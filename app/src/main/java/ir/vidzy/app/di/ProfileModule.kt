package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.repository.ProfileRepository
import ir.vidzy.data.source.ProfileDataSource
import ir.vidzy.domain.repository.IProfileRepository
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase


@Module
@InstallIn(ActivityComponent::class)
abstract class ProfileBindingModule {

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository) : IProfileRepository
}

@Module
@InstallIn(ActivityComponent::class)
class ProfileModule {

    @Provides
    fun provideProfileRepositoryUseCase(profileRepository: ProfileRepository): ProfileRepositoryUseCase = ProfileRepositoryUseCase(profileRepository)

    @Provides
    fun provideProfileDataSource(
        userDAO: UserDAO
    ): ProfileDataSource = ProfileDataSource(userDAO)

}
package ir.vidzy.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.repository.EnvironmentRepository
import ir.vidzy.domain.repository.IEnvironmentRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class EnvironmentBindingModule {

    @Binds
    abstract fun bindEnvironmentRepository(
        environmentRepository: EnvironmentRepository
    ): IEnvironmentRepository
}

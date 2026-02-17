package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.EnvironmentRepository
import ir.kidzyland.domain.repositories.IEnvironmentRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class EnvironmentBindingModule {

    @Binds
    abstract fun bindEnvironmentRepository(environmentRepository: EnvironmentRepository): IEnvironmentRepository
}

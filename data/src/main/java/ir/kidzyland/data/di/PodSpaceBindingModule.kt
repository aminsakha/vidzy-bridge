package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.domain.repositories.IPodSpaceRepository
import podspace.PodSpaceRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class PodSpaceBindingModule {
    @Binds
    abstract fun bindPodSpaceRepository(podSpaceRepository: PodSpaceRepository): IPodSpaceRepository
}

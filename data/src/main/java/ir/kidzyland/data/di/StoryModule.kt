package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.StoryRepository
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingStoryModule {
    @Binds
    @Singleton
    abstract fun bindStoryRepository(storyRepository: StoryRepository): IStoryRepository
}

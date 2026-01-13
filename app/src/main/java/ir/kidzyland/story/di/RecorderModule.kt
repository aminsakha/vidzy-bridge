package ir.kidzyland.story.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.story.util.recordAudio.AudioRecorderManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RecorderModule {

    @Provides
    @Singleton
    fun provideAudioRecorderManager(): AudioRecorderManager {
        return AudioRecorderManager()
    }

}
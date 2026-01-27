package ir.kidzyland.story.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.domain.usecases.profile.GetNightModeUseCase
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.story.view.utils.ThemeHelper
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ThemeModule {

    @Provides
    @Singleton
    fun provideThemeHelper(
        @ApplicationContext context: Context,
        getNightModeUseCase: GetNightModeUseCase,
        setNightModeUseCase: SetNightModeUseCase,
    ): ThemeHelper {
        return ThemeHelper(
            context,
            getNightModeUseCase = getNightModeUseCase,
            setNightModeUseCase = setNightModeUseCase,
        )
    }
}

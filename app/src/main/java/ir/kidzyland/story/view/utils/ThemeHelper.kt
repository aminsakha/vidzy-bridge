package ir.kidzyland.story.view.utils

import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.domain.usecases.profile.GetNightModeUseCase
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.story.model.NightModeUiModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeHelper
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val getNightModeUseCase: GetNightModeUseCase,
    private val setNightModeUseCase: SetNightModeUseCase,
) {

    var isNightMode: Boolean = isDarkMode()

    private fun isDarkMode(): Boolean {
        val nightModeFlags =
            context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    fun getNightMode() = getNightModeUseCase()

    fun updateNightMode() {
        val selectedNightMode = getNightModeUseCase()
        isNightMode =
            when (selectedNightMode) {
                NightModeUiModel.AUTO.name -> isDarkMode()
                NightModeUiModel.NIGHT.name -> true
                else -> false
            }
    }

    fun changeNightMode(nightMode: NightModeUiModel) {
        setNightModeUseCase(nightMode.name)
        updateNightMode()
    }
}

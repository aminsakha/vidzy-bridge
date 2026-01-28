package ir.kidzyland.story.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import javax.inject.Inject

@HiltViewModel
class MusicPreferenceViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
) : BaseViewModel() {

    fun isBackgroundMusicMuted(): Boolean {
        return profileRepositoryUseCase.isMusicMute()
    }
}
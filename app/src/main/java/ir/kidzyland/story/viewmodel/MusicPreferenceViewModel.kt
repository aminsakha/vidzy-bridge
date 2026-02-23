package ir.kidzyland.story.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.profile.IsMusicMuteUseCase
import javax.inject.Inject

@HiltViewModel
class MusicPreferenceViewModel @Inject constructor(
    private val isMusicMuteUseCase: IsMusicMuteUseCase,
) : BaseViewModel() {

    fun isBackgroundMusicMuted(): Boolean {
        return isMusicMuteUseCase()
    }
}
package ir.vidzy.app.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.general.ReadMusicStateUseCase
import javax.inject.Inject

@HiltViewModel
class MusicPreferenceViewModel @Inject constructor(
    private val readMusicStateUseCase: ReadMusicStateUseCase
) : BaseViewModel() {

    fun isBackgroundMusicMuted(): Boolean {
        return readMusicStateUseCase()
    }
}

package ir.vidzy.app.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import javax.inject.Inject

@HiltViewModel
class MusicPreferenceViewModel @Inject constructor(
    private val baseRepositoryUseCase: BaseRepositoryUseCase
) : BaseViewModel() {

    fun isBackgroundMusicMuted(): Boolean {
        return baseRepositoryUseCase.readMusicState()
    }
}

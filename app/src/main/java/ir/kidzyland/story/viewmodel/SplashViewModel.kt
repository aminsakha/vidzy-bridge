package ir.kidzyland.story.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.repositories.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val eventManager: EventManager,
    private val profileRepository: ProfileRepository
) : BaseViewModel() {

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    fun isBackgroundMusicMuted(): Boolean {
        return profileRepository.isMusicMute()
    }
}

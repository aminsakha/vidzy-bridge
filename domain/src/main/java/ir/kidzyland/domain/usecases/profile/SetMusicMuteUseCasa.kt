package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class SetMusicMuteUseCasa @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(mute: Boolean) = profileRepository.setMusicMute(mute)
}

package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class SetMusicStateUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(isMute: Boolean) {
        repository.setMusicState(isMute)
    }
}

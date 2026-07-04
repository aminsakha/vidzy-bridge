package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class ReadMusicStateUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(): Boolean {
        return repository.readMusicState()
    }
}

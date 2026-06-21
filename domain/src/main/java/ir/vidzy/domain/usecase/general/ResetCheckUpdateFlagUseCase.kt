package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class ResetCheckUpdateFlagUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke() {
        repository.resetCheckUpdateFlag()
    }
}

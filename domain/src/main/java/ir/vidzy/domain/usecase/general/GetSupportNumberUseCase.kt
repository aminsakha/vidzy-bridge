package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class GetSupportNumberUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(): String {
        return repository.getSupportNumber()
    }
}
package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class GetAboutUsUseCase @Inject constructor(private val repository: IGeneralRepository) {
    suspend operator fun invoke(): Result<String> {
        return repository.getAboutUsText()
    }
}

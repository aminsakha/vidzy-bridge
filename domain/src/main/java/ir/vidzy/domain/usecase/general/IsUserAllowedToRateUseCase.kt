package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class IsUserAllowedToRateUseCase @Inject constructor(private val repository: IGeneralRepository) {
    suspend operator fun invoke(marketType: String) =
        repository.isUserAllowedToRate(marketType)
}
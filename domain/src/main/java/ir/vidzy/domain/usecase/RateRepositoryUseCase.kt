package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IRateRepository
import javax.inject.Inject

class RateRepositoryUseCase @Inject constructor(
    private val rateRepository: IRateRepository
) {
    suspend operator fun invoke(marketType: String) =
        rateRepository.isUserAllowedToRate(marketType)
}

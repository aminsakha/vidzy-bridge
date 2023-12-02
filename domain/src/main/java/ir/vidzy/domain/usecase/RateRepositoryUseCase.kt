package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IRateRepository
import java.util.Date
import javax.inject.Inject

class RateRepositoryUseCase @Inject constructor(private val iRateRepository: IRateRepository) {

    suspend fun isUserAllowedToRate(marketType: String) =
        iRateRepository.isUserAllowedToRate(marketType)

    fun setDontShowDate(newDate: Date) = iRateRepository.setDontShowDate(newDate)

    fun setRememberMeDate(newDate: Date) = iRateRepository.setRememberMeDate(newDate)
}
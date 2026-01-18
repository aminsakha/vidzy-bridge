package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IRateRepository
import java.util.Date
import javax.inject.Inject

class SetRateRememberMeDateUseCase @Inject constructor(
    private val rateRepository: IRateRepository
) {
    operator fun invoke(newDate: Date) {
        rateRepository.setRememberMeDate(newDate)
    }
}

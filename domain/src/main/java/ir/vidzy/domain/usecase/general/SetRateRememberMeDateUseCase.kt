package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import java.util.Date
import javax.inject.Inject

class SetRateRememberMeDateUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(newDate: Date) {
        repository.setRememberMeDate(newDate)
    }
}

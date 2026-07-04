package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import java.util.Date
import javax.inject.Inject

class SetRateDontShowDateUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(newDate: Date) {
        repository.setDontShowDate(newDate)
    }
}

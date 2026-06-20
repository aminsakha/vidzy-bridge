package ir.vidzy.domain.usecase.setting

import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class CalculateUsedUsageTimeUseCase
@Inject
constructor(private val repository: ISettingRepository) {
    operator fun invoke(usageTime: Long) {
        return repository.calculateUsedUsageTime(usageTime)
    }
}

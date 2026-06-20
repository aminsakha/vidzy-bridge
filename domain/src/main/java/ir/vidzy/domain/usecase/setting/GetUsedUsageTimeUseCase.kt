package ir.vidzy.domain.usecase.setting

import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class GetUsedUsageTimeUseCase @Inject constructor(private val repository: ISettingRepository) {
    operator fun invoke(): Long {
        return repository.getUsedUsageTime()
    }
}

package ir.vidzy.domain.usecase.setting

import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class GetWholeUsageTimeUseCase @Inject constructor(private val repository: ISettingRepository) {
    operator fun invoke(): Long {
        return repository.getWholeUsageTime()
    }
}

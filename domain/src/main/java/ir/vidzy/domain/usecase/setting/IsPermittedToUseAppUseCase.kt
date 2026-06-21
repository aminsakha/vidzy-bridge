package ir.vidzy.domain.usecase.setting

import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class IsPermittedToUseAppUseCase @Inject constructor(private val repository: ISettingRepository) {
    operator fun invoke(): Boolean {
        return repository.isPermittedToUseApp()
    }
}

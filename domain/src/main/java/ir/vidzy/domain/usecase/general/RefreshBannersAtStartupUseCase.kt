package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class RefreshBannersAtStartupUseCase @Inject constructor(
    private val repository: IGeneralRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refreshBannersAtStartup()
    }
}

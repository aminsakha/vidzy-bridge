package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class CheckForUpdateUseCase @Inject constructor(private val baseInfoRepository: IBaseInfoRepository) {

    suspend operator fun invoke(currentVersionCode: Int) =
        baseInfoRepository.checkForUpdate(currentVersionCode)
}

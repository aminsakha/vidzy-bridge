package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class GetRemoteConfigUseCase
@Inject
constructor(private val baseInfoRepository: IBaseInfoRepository) {

    suspend operator fun invoke(currentVersionCode: Int? = null) =
        baseInfoRepository.getRemoteConfig(currentVersionCode)
}

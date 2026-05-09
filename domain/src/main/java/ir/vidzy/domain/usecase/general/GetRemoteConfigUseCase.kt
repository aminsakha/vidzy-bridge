package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.RemoteConfigInfo
import ir.vidzy.domain.repository.IGeneralRepository
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import javax.inject.Inject

class GetRemoteConfigUseCase @Inject constructor(
    private val generalRepository: IGeneralRepository,
    private val logoutUseCase: LogoutUseCase
) {

    suspend operator fun invoke(currentVersionCode: Int, flavor: String): Result<RemoteConfigInfo> {
        return checkForceLogout(currentVersionCode, flavor)
    }

    private suspend fun checkForceLogout(
        currentVersionCode: Int,
        flavor: String
    ): Result<RemoteConfigInfo> {
        when (val result = generalRepository.getRemoteConfig(currentVersionCode, flavor)) {
            is Result.Success -> {
                if (result.data.needForceLogout) logoutUseCase()

                return Result.Success(result.data)
            }

            is Result.Error -> return Result.Error(result.error)
        }
    }


}

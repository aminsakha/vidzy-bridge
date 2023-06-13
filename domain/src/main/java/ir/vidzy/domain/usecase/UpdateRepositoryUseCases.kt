package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IUpdateRepository
import javax.inject.Inject

class UpdateRepositoryUseCases @Inject constructor(private val iUpdateRepository: IUpdateRepository) {

    suspend fun checkForUpdate(currentVersionCode: Int) = iUpdateRepository.checkForUpdate(currentVersionCode)

    suspend fun resetCheckUpdateFlag() = iUpdateRepository.resetCheckUpdateFlag()

    suspend fun setAppParameters(versionName: String, versionCode: Int)  = iUpdateRepository.setAppParameters(versionName,versionCode)

}
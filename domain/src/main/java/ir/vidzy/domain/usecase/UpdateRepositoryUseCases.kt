package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IUpdateRepository
import javax.inject.Inject

class UpdateRepositoryUseCases @Inject constructor(private val iUpdateRepository: IUpdateRepository) {

    suspend fun checkForUpdate(currentVersionCode: Int, flavor:String) = iUpdateRepository.checkForUpdate(currentVersionCode, flavor)

    suspend fun resetCheckUpdateFlag() = iUpdateRepository.resetCheckUpdateFlag()

}
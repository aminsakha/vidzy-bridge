package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IUpdateRepository
import javax.inject.Inject

class UpdateRepositoryUseCases @Inject constructor(private val iUpdateRepository: IUpdateRepository) {

    suspend fun checkForUpdate(currentVersionCode: Int) =
        iUpdateRepository.checkForUpdate(currentVersionCode)

    fun resetCheckUpdateFlag() = iUpdateRepository.resetCheckUpdateFlag()


}
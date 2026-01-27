package ir.kidzyland.domain.usecases.update

import ir.kidzyland.domain.repositories.IUpdateRepository
import javax.inject.Inject

class CheckForUpdateUseCase @Inject constructor(private val iUpdateRepository: IUpdateRepository) {

    suspend operator fun invoke(currentVersionCode: Int) =
        iUpdateRepository.checkForUpdate(currentVersionCode)
}

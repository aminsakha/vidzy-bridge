package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val iProfileRepository: IProfileRepository) {

    suspend fun getProfile() = iProfileRepository.getProfile()

}
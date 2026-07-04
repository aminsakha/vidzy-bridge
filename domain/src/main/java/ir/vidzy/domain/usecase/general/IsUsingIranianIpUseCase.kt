package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class IsUsingIranianIpUseCase @Inject constructor(private val repository: IGeneralRepository) {
    suspend operator fun invoke() = repository.isUsingIranianIp()
}

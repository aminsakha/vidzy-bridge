package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IIpAddressRepository
import javax.inject.Inject

class IpAddressRepositoryUseCase @Inject constructor(
    private val ipAddressRepository: IIpAddressRepository
) {
    suspend operator fun invoke() = ipAddressRepository.isUsingIranianIp()
}

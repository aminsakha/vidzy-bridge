package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IIpAddressRepository
import javax.inject.Inject

class IpAddressRepositoryUseCase @Inject constructor(private val iIpAddressRepository: IIpAddressRepository) {

    suspend fun isUsingIranianIp() = iIpAddressRepository.isUsingIranianIp()

}
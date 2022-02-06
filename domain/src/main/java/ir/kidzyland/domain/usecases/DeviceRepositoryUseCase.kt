package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IDeviceRepository
import javax.inject.Inject

class DeviceRepositoryUseCase @Inject constructor(private val iDeviceRepository: IDeviceRepository) {

    suspend fun registerDeviceToken(deviceId: String) =
        iDeviceRepository.registerDeviceToken(deviceId)
}
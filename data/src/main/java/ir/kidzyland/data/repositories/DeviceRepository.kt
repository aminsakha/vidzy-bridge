package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.DeviceDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IDeviceRepository
import javax.inject.Inject

class DeviceRepository @Inject constructor(private val deviceDataSource: DeviceDataSource) :
    IDeviceRepository {

    override suspend fun registerDeviceToken(deviceId: String): Result<Unit> {
        return deviceDataSource.registerDevice(deviceId)
    }
}
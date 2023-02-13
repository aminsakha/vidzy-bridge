package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result

interface IDeviceRepository {

    suspend fun registerDeviceToken(deviceId: String): Result<Unit>

}
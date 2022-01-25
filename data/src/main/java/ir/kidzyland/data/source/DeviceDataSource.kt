package ir.kidzyland.data.source

import ir.kidzyland.data.api.DeviceApiService
import ir.kidzyland.data.models.body.DeviceTokenBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class DeviceDataSource @Inject constructor(
    private val deviceApiService: DeviceApiService,
    private val storyPreferences: StoryPreferences
) {

    /**
     * Send or update firebase device token
     */
    suspend fun registerDevice(deviceId: String): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        // first check if it's same as the old one, do nothing
        storyPreferences.firebaseToken?.let {
            if (it == deviceId)
                return Result.Success(Unit)
        }


        return when (deviceApiService.registerDeviceToken(DeviceTokenBody(deviceId))) {
            is NetworkResponse.Success -> {
                // save device id
                storyPreferences.firebaseToken = deviceId
                Result.Success(Unit)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


}
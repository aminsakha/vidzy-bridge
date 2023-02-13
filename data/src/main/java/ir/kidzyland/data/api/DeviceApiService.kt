package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.DeviceTokenBody
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface DeviceApiService {

    /**
     * Save or update firebase device token on the server
     */

    @NeedAuthentication
    @POST("/api/Device/Register")
    suspend fun registerDeviceToken(
        @Body deviceTokenBody: DeviceTokenBody
    ) : GenericResponse<Unit>

}
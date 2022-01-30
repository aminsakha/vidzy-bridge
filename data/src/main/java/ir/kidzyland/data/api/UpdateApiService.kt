package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.UpdateResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET

interface UpdateApiService {

    @GET("/api/MobileInfo/GetLast")
    suspend fun checkForUpdate(): GenericResponse<UpdateResponse>

}
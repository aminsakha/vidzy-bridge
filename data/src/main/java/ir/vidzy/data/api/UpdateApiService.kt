package ir.vidzy.data.api

import ir.vidzy.data.model.response.UpdateInfoResponse
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface UpdateApiService {

    @GET("api/content/getApplicationInfo")
    suspend fun checkForUpdate(
        @Query("marketType")
        marketType: String
    ): GenericResponse<UpdateInfoResponse>

}
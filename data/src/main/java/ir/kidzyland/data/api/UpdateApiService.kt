package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.update.UpdateDTO
import retrofit2.http.GET
import retrofit2.http.Query

interface UpdateApiService {

    @GET("api/content/application-info")
    suspend fun checkForUpdate(
        @Query("offset") offset: Int = 0,
        @Query("size") size: Int = 10,
        @Query("appType") appType: String = "MOBILE",
    ): GenericResponse<UpdateDTO>

}
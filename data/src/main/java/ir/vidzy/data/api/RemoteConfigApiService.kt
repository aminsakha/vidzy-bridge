package ir.vidzy.data.api

import ir.vidzy.data.model.response.RemoteConfigDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RemoteConfigApiService {

    @GET("api/content/remote-config")
    suspend fun getRemoteConfig(
        @Query("marketType")
        marketType: String
    ): GenericResponse<RemoteConfigDto>

}

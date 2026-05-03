package ir.vidzy.data.api

import ir.vidzy.data.model.response.GeneralSettingDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface UpdateApiService {

    @GET("api/content/general-settings/V2")
    suspend fun checkForUpdate(
        @Query("marketType")
        marketType: String
    ): GenericResponse<GeneralSettingDto>

}

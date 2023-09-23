package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RateApiService {

    @NeedAuthentication
    @GET("api/product/isUserAllowedToRate")
    suspend fun isUserAllowedToRate(
        @Query("marketType") marketType: String
    ): GenericResponse<Boolean>
}
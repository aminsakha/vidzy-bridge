package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.BannerResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BannerApiService {


    @GET("/api/Banner/GetAll")
    suspend fun getAllBanners(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
        @Query("type") type: Int = 0,
        ): GenericResponse<BannerResponse>
}
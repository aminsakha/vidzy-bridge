package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.BannerItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BannerApiService {


    @GET("api/content/banners")
    suspend fun getAllBanners(
        @Query("offset") page: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("bannerType") type: String = "SLIDER",
    ): GenericResponse<BannerItem>
}
package ir.vidzy.data.api

import ir.vidzy.core.data.ApiEnvelope
import ir.vidzy.data.model.response.home.HomeSectionDto
import retrofit2.Response
import retrofit2.http.GET

interface HomeApiService {
    @GET("api/v2/product/home-sections")
    suspend fun getHomeSections(): Response<ApiEnvelope<List<HomeSectionDto>>>
}

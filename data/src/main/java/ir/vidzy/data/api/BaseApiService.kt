package ir.vidzy.data.api

import ir.vidzy.data.model.response.AboutUsResponse
import ir.vidzy.data.model.response.PrivacyResponse
import ir.vidzy.data.model.response.PromotionResponse
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET

interface BaseApiService {

    @GET("api/content/getAboutUs")
    suspend fun getAboutUs() : GenericResponse<AboutUsResponse>

    @GET("api/content/getPrivacyPolicy")
    suspend fun getPrivacyPolicy() : GenericResponse<PrivacyResponse>

    @GET("api/content/getPromotionBanner")
    suspend fun getPromotionBanner() : GenericResponse<PromotionResponse>

}
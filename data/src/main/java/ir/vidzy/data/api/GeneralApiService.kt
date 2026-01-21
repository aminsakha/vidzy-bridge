package ir.vidzy.data.api

import ir.vidzy.data.model.response.AboutUsResponseDto
import ir.vidzy.data.model.response.PrivacyResponseDto
import ir.vidzy.data.model.response.PromotionResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET

interface GeneralApiService {

    @GET("api/content/getAboutUs")
    suspend fun getAboutUs() : GenericResponse<AboutUsResponseDto>

    @GET("api/content/getPrivacyPolicy")
    suspend fun getPrivacyPolicy() : GenericResponse<PrivacyResponseDto>

    @GET("api/content/getPromotionBanner")
    suspend fun getPromotionBanner() : GenericResponse<PromotionResponseDto>

}
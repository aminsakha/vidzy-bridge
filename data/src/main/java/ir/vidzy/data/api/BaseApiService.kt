package ir.vidzy.data.api

import ir.vidzy.data.model.response.AboutUsResponse
import ir.vidzy.data.model.response.PrivacyResponse
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET

interface BaseApiService {

    @GET("api/baseinfo/getAboutUs")
    suspend fun getAboutUs() : GenericResponse<AboutUsResponse>

    @GET("api/baseinfo/getPrivacyPolicy")
    suspend fun getPrivacyPolicy() : GenericResponse<PrivacyResponse>

}
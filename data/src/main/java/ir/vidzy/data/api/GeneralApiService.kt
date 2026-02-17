package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.CrashReportBody
import ir.vidzy.data.model.response.AboutUsDto
import ir.vidzy.data.model.response.IpAddressDto
import ir.vidzy.data.model.response.PrivacyDto
import ir.vidzy.data.model.response.PromotionDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface GeneralApiService {

    @GET("api/content/getAboutUs")
    suspend fun getAboutUs() : GenericResponse<AboutUsDto>

    @GET("api/content/getPrivacyPolicy")
    suspend fun getPrivacyPolicy() : GenericResponse<PrivacyDto>

    @GET("api/content/getPromotionBanner")
    suspend fun getPromotionBanner() : GenericResponse<PromotionDto>

    /**
     * Send crash report data to the server
     */
    @NeedAuthentication
    @POST("api/content/crashReport/save/v3")
    suspend fun reportCrash(@Body crashReportBody: CrashReportBody): GenericResponse<Unit>

    /**
     * get user ip
     */
    @GET("")
    suspend fun getPublicIpAddress(
        @Url baseUrl: String = "https://api.ipify.org/"
    ): String

    @GET("")
    suspend fun isUsingIranianIp(
        @Url baseUrl: String = "https://api.ipbase.com/v1/json/",
    ): IpAddressDto

    /** rate */
    @NeedAuthentication
    @GET("api/product/isUserAllowedToRate")
    suspend fun isUserAllowedToRate(
        @Query("marketType") marketType: String
    ): GenericResponse<Boolean>

}
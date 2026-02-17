package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.CrashReportBodyDto
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.*
import retrofit2.http.*

interface GeneralApiService {

    @GET("api/content/getAboutUs")
    suspend fun getAboutUs() : GenericResponse<AboutUsResponseDto>

    @GET("api/content/getPrivacyPolicy")
    suspend fun getPrivacyPolicy() : GenericResponse<PrivacyResponseDto>

    @GET("api/content/getBanners")
    suspend fun getBanners(): NetworkResponse<GetBannersResponseDto, ResponseErrorDto>

    /**
     * Send crash report data to the server
     */
    @NeedAuthentication
    @POST("api/content/crashReport/save/v3")
    suspend fun reportCrash(@Body crashReportBody: CrashReportBodyDto): GenericResponse<Unit>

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
    ): IpAddressResponseResponseDto

    /** rate */
    @NeedAuthentication
    @GET("api/product/isUserAllowedToRate")
    suspend fun isUserAllowedToRate(
        @Query("marketType") marketType: String
    ): GenericResponse<Boolean>

}

package ir.vidzy.data.api

import ir.vidzy.data.model.response.IpAddressResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface IpAddressApiService {


    @GET("")
    suspend fun getPublicIpAddress(
        @Url baseUrl: String = "https://api.ipify.org/"
    ): String

    @GET("")
    suspend fun isUsingIranianIp(
        @Url baseUrl: String = "https://api.ipbase.com/v1/json/",
    ): IpAddressResponse
}
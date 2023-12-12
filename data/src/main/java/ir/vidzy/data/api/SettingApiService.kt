package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.SettingItem
import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.data.model.response.adapter.NetworkResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface SettingApiService {

    @NeedAuthentication
    @GET("api/user-setting")
    suspend fun getUserSetting(): GenericResponse<SettingItem>


    @NeedAuthentication
    @GET("api/user-setting/forgetPassword")
    suspend fun forgetSettingPassword(
        @Query("mobile") mobile: String
    ): GenericResponse<String>

    @NeedAuthentication
    @POST("api/user-setting")
    suspend fun saveSettingChanges(
        @Body settingItem: SettingItem
    ): GenericResponse<SettingItem>


}
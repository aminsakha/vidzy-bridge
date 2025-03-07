package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.GuidResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET

interface CampaignApiService {

    @GET("/api/Guide/GetAllGuide")
    suspend fun getAllGuide(): GenericResponse<GuidResponse>

}
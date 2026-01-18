package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.CrashReportBodyDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CrashApiService {

    /**
     * Send crash report data to the server
     */
    @NeedAuthentication
    @POST("api/content/crashReport/save/v3")
    suspend fun reportCrash(@Body crashReportBody: CrashReportBodyDto): GenericResponse<Unit>
}

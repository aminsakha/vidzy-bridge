package ir.vidzy.data.api

import ir.vidzy.data.model.body.CrashReportBody
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CrashApiService {

    /**
     * Send crash report data to the server
     */
    @POST("api/content/crashReport/save")
    suspend fun reportCrash(@Body crashReportBody: CrashReportBody): GenericResponse<Unit>
}
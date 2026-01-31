package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.crash.body.CrashReportBodyDTO
import retrofit2.http.Body
import retrofit2.http.POST

interface CrashApiService {

    /**
     * Send crash report data to the server
     */
    @POST("api/content/crash-report")
    suspend fun reportCrash(@Body crashReportBodyDTO: CrashReportBodyDTO): GenericResponse<Unit>
}
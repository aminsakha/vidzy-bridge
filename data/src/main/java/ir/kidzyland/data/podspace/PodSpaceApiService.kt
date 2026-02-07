package ir.kidzyland.data.podspace

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.api.middleware.PodSpaceNeedAuthentication
import ir.kidzyland.data.models.response.PodSpaceUploadFileResponseDTO
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface PodSpaceApiService {

    @NeedAuthentication
    @Multipart
    @Headers("CONNECT_TIMEOUT:60000", "READ_TIMEOUT:120000", "WRITE_TIMEOUT:120000")
    @POST("/api/usergroups/PODAVATARMANAGER/files?uniqueName=false")
    suspend fun uploadFile(@Part file: MultipartBody.Part): Response<PodSpaceUploadFileResponseDTO>

    @PodSpaceNeedAuthentication
    @GET("/api/files/uploaded_file_info/{fingerprint}")
    suspend fun getUploadedFileData(
        @Path("fingerprint") fingerprint: String
    ): Response<PodSpaceUploadFileResponseDTO>
}

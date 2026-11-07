package ir.kidzyland.data.podspace

import ir.kidzyland.data.api.middleware.PodSpaceNeedAuthentication
import ir.kidzyland.data.models.response.PodSpaceUploadFileResponseDTO
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface PodSpaceApiService {

    @PodSpaceNeedAuthentication
    @Multipart
    @POST("/api/usergroups/{userGroupHash}/files?uniqueName=false")
    suspend fun uploadChallengeFile(
        @Path("userGroupHash") userGroupHash: String,
        @Part file: MultipartBody.Part,
    ): Response<PodSpaceUploadFileResponseDTO>

}

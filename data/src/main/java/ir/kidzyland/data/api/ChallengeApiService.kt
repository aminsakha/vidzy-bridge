package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.ChallengeAnswersBody
import ir.kidzyland.data.models.response.ChallengeQuestionDto
import ir.kidzyland.data.models.response.ChallengeResponseDto
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChallengeApiService {

    @GET("api/challenge/all")
    suspend fun getAllChallenges(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
    ): GenericResponse<ChallengeResponseDto>

    @GET("api/challenge/{id}")
    suspend fun getChallengeDetail(
        @Path("id") id: Long
    ): GenericResponse<ChallengeResponseDto>

    @NeedAuthentication
    @POST("api/challenge/next/remind")
    suspend fun remindNextChallenge(): GenericResponse<Unit>

    @NeedAuthentication
    @GET("api/challenge/questions/{challengeId}")
    suspend fun getChallengeQuestions(
        @Path("challengeId") challengeId: Long
    ): GenericResponse<ChallengeQuestionDto>

    @NeedAuthentication
    @POST("api/challenge/answers")
    suspend fun submitChallengeAnswer(
        @Body challengeAnswers: ChallengeAnswersBody
    ): GenericResponse<Unit>

    @NeedAuthentication
    @GET("api/challenge/{challengeId}/participation")
    suspend fun hasUserParticipatedInChallenge(
        @Path("challengeId") challengeId: Long
    ): GenericResponse<Boolean>

    @NeedAuthentication
    @GET("api/challenge/upload-permissions")
    suspend fun getVerificationFolderHash(): GenericResponse<String>

}
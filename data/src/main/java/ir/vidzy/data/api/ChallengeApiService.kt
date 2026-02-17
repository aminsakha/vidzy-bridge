package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.ChallengeAnswersBodyDto
import ir.vidzy.data.model.response.ChallengeQuestionResponseDto
import ir.vidzy.data.model.response.ChallengeResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.*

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
    ): GenericResponse<ChallengeQuestionResponseDto>

    @NeedAuthentication
    @POST("api/challenge/answers")
    suspend fun registerChallengeAnswer(
        @Body challengeAnswers: ChallengeAnswersBodyDto
    ): GenericResponse<Unit>

    @NeedAuthentication
    @GET("api/challenge/{challengeId}/participation")
    suspend fun hasUserParticipatedInChallenge(
        @Path("challengeId") challengeId: Long
    ): GenericResponse<Boolean>

}

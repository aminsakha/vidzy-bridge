package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.ChallengeAnswersBody
import ir.vidzy.data.model.response.ChallengeBannerDto
import ir.vidzy.data.model.response.ChallengeQuestionDto
import ir.vidzy.data.model.response.ChallengeDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChallengeApiService {

    @GET("api/content/general-settings")
    suspend fun getChallengeBanner(
        @Query("marketType")
        marketType: String
    ): GenericResponse<ChallengeBannerDto>


    @GET("api/challenge/all")
    suspend fun getAllChallenges(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
    ): GenericResponse<ChallengeDto>

    @GET("api/challenge/{id}")
    suspend fun getChallengeDetail(
        @Path("id") id: Long
    ): GenericResponse<ChallengeDto>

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
    suspend fun registerChallengeAnswer(
        @Body challengeAnswers: ChallengeAnswersBody
    ): GenericResponse<Unit>

    @NeedAuthentication
    @GET("api/challenge/{challengeId}/participation")
    suspend fun hasUserParticipatedInChallenge(
        @Path("challengeId") challengeId: Long
    ): GenericResponse<Boolean>

}

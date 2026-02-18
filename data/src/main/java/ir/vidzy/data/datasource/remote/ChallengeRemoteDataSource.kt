package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.ChallengeApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapFirstOrError
import ir.vidzy.data.model.body.toBody
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeSubmission
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRemoteDataSource @Inject constructor(
    private val challengeApiService: ChallengeApiService
) {

    suspend fun getChallengeBanner(marketType: String): Result<String> =
        challengeApiService.getChallengeBanner(marketType)
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it.challengesHeaderImage ?: "" }
            )

    suspend fun getAllChallenges(page: Int, pageSize: Int): Result<List<Challenge>> =
        challengeApiService.getAllChallenges(
            offset = calculateOffsetFromPageNum(page, pageSize),
            pageSize = pageSize
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() }
        )

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeApiService.getChallengeDetail(challengeId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult
            )


    suspend fun remindNextChallenge(): Result<String> =
        challengeApiService.remindNextChallenge()
            .mapEntityOrError(
                getOne = { it.message },
                mapOne = { it }
            )

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        challengeApiService.getChallengeQuestions(challengeId)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )

    suspend fun registerAnswers(answers: ChallengeSubmission): Result<String> {
        val data = answers.toBody()
        return challengeApiService.registerChallengeAnswer(data)
            .mapEntityOrError(
                getOne = { it.message },
                mapOne = { it }
            )
    }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        challengeApiService.hasUserParticipatedInChallenge(challengeId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.NotFound
            )
}

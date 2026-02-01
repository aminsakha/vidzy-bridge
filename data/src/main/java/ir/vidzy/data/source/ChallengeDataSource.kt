package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.ChallengeApiService
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapFirstOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.toBody
import ir.vidzy.data.source.paging.GetAllChallengePagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeSubmission
import javax.inject.Inject

class ChallengeDataSource @Inject constructor(
    private val challengeApiService: ChallengeApiService
) : BaseDataSource() {

    suspend fun getChallengeBanner(marketType: String): Result<String> =
        challengeApiService.getChallengeBanner(marketType)
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it.challengesHeaderImage ?: "" }
            )

    fun getAllChallenges(pageSize: Int): Pager<Int, Challenge> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { GetAllChallengePagingSource(challengeApiService) }
        )
    }

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeApiService.getChallengeDetail(challengeId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult
            )


    suspend fun remindNextChallenge(): Result<String> =
        requireLogin(::userNotLoggedIn) {
            challengeApiService.remindNextChallenge()
                .mapEntityOrError(
                    getOne = { it.message },
                    mapOne = { it }
                )
        }


    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        requireLogin(::userNotLoggedIn) {
            challengeApiService.getChallengeQuestions(challengeId)
                .mapEntitiesOrError(
                    getList = { it.result },
                    mapItem = { it.toDomain() }
                )
        }

    suspend fun registerAnswers(answers: ChallengeSubmission): Result<String> =
        requireLogin(::userNotLoggedIn) {
            val data = answers.toBody()
            challengeApiService.registerChallengeAnswer(data)
                .mapEntityOrError(
                    getOne = { it.message },
                    mapOne = { it }
                )
        }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        requireLogin(::userNotLoggedIn) {
            challengeApiService.hasUserParticipatedInChallenge(challengeId)
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = { it },
                    nullError = Error.NotFound
                )
        }
}
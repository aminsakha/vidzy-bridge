package ir.vidzy.data.repository

import androidx.paging.PagingData
import ir.vidzy.data.source.ChallengeDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeSubmission
import ir.vidzy.domain.repository.IChallengeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChallengeRepository @Inject constructor(
    private val challengeDataSource: ChallengeDataSource
) : IChallengeRepository {

    override suspend fun getChallengeBanner(marketType: String): Result<String> =
        challengeDataSource.getChallengeBanner(marketType)

    override fun getAllChallenges(pageSize: Int): Flow<PagingData<Challenge>> =
        challengeDataSource.getAllChallenges(pageSize).flow

    override suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeDataSource.getChallengeDetail(challengeId)

    override suspend fun remindNextChallenge(): Result<String> =
        challengeDataSource.remindNextChallenge()

    override suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        challengeDataSource.getChallengeQuestions(challengeId)

    override suspend fun registerAnswers(answers: ChallengeSubmission): Result<String> =
        challengeDataSource.registerAnswers(answers)

    override suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        challengeDataSource.hasUserParticipatedInChallenge(challengeId)

}
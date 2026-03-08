package ir.vidzy.data.repository

import androidx.paging.*
import ir.vidzy.data.datasource.local.GeneralLocalDataSource
import ir.vidzy.data.datasource.paging.GetAllChallengePagingDataSource
import ir.vidzy.data.datasource.remote.ChallengeRemoteDataSource
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ChallengeRepository
@Inject
constructor(
    private val challengeRemoteDataSource: ChallengeRemoteDataSource,
    private val generalLocalDataSource: GeneralLocalDataSource,
    private val preferences: VidzyPreferences,
) : IChallengeRepository {

    override suspend fun getChallengeBanner(marketType: String): Result<ChallengeBanner> =
        generalLocalDataSource.getChallengeBanner()

    override fun getAllChallenges(pageSize: Int): Flow<PagingData<Challenge>> =
        Pager(
                config =
                    PagingConfig(
                        pageSize = pageSize,
                        initialLoadSize = pageSize,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = { GetAllChallengePagingDataSource(challengeRemoteDataSource) },
            )
            .flow

    override suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeRemoteDataSource.getChallengeDetail(challengeId)

    override suspend fun remindNextChallenge(): Result<String> =
        requireLogin(preferences::userNotLoggedIn) {
            challengeRemoteDataSource.remindNextChallenge()
        }

    override suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        requireLogin(preferences::userNotLoggedIn) {
            challengeRemoteDataSource.getChallengeQuestions(challengeId)
        }

    override suspend fun registerAnswers(answers: ChallengeSubmission): Result<String> =
        requireLogin(preferences::userNotLoggedIn) {
            challengeRemoteDataSource.registerAnswers(answers)
        }

    override suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        requireLogin(preferences::userNotLoggedIn) {
            challengeRemoteDataSource.hasUserParticipatedInChallenge(challengeId)
        }
}

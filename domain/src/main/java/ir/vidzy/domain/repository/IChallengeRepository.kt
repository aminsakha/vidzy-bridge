package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeAnswer
import ir.vidzy.domain.model.ChallengeQuestion
import kotlinx.coroutines.flow.Flow

interface IChallengeRepository {

    suspend fun getChallengeBanner(marketType: String): Result<String>

    fun getAllChallenges(pageSize: Int): Flow<PagingData<Challenge>>

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge>

    suspend fun remindNextChallenge(): Result<String>

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>>

    suspend fun registerAnswers(answers: ChallengeAnswer): Result<String>

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean>
}
package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*

interface IChallengeRepository {

    suspend fun getChallengeBanner(marketType: String): Result<ChallengeBanner>

    suspend fun getAllChallenges(): Result<List<Challenge>>

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge>

    suspend fun remindNextChallenge(): Result<String>

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>>

    suspend fun registerAnswers(answers: ChallengeSubmission): Result<String>

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean>
}

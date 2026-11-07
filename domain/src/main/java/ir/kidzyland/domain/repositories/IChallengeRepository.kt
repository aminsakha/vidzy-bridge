package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import kotlinx.coroutines.flow.Flow

interface IChallengeRepository {

    suspend fun getAllChallenges(pageSize: Int): Flow<PagingData<Challenge>>

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge>

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>>

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String>

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean>

    fun uploadFile(uri: String, maxSizeBytes: Long, mimeTypes: List<String>): Flow<Result<PodSpaceUploadFile>>
}

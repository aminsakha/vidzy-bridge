package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import java.io.File
import kotlinx.coroutines.flow.Flow

interface IChallengeRepository {

    suspend fun getActiveChallenge(): Result<Challenge>

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge>

    suspend fun remindNextChallenge(): Result<String>

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>>

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String>

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean>

    suspend fun uploadAudio(file: File): Flow<Result<PodSpaceUploadFile>>
}

package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Challenge
import ir.kidzyland.domain.models.ChallengeAnswer
import ir.kidzyland.domain.models.ChallengeQuestion
import ir.kidzyland.domain.models.PodSpaceUploadFile
import kotlinx.coroutines.flow.Flow
import java.io.File

interface IChallengeRepository {

    suspend fun getActiveChallenge(): Result<Challenge>

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge>

    suspend fun remindNextChallenge(): Result<String>

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>>

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String>

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean>

    suspend fun uploadAudio(file: File): Flow<Result<PodSpaceUploadFile>>
}
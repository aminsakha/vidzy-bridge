package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.ChallengeDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Challenge
import ir.kidzyland.domain.models.ChallengeAnswer
import ir.kidzyland.domain.models.ChallengeQuestion
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.repositories.IChallengeRepository
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class ChallengeRepository @Inject constructor(
    private val challengeDataSource: ChallengeDataSource
): IChallengeRepository {

    override suspend fun getActiveChallenge(): Result<Challenge> =
        challengeDataSource.getActiveChallenge()

    override suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeDataSource.getChallengeDetail(challengeId)

    override suspend fun remindNextChallenge(): Result<String> =
        challengeDataSource.remindNextChallenge()

    override suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        challengeDataSource.getChallengeQuestions(challengeId)

    override suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> =
        challengeDataSource.submitAnswers(answers)

    override suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        challengeDataSource.hasUserParticipatedInChallenge(challengeId)

    override suspend fun uploadAudio(file: File): Flow<Result<PodSpaceUploadFile>> {
        return challengeDataSource.uploadAudioToPodSpace(file)
    }

}
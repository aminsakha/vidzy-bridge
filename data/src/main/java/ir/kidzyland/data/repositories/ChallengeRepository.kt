package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.ChallengeRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.repositories.IChallengeRepository
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ChallengeRepository
@Inject
constructor(
    override val storyPreferences: StoryPreferences,
    private val challengeRemoteDataSource: ChallengeRemoteDataSource,
) : BaseRepository, IChallengeRepository {

    override suspend fun getActiveChallenge(): Result<Challenge> =
        challengeRemoteDataSource.getActiveChallenge()

    override suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeRemoteDataSource.getChallengeDetail(challengeId)

    override suspend fun remindNextChallenge(): Result<String> = requireLogin {
        challengeRemoteDataSource.remindNextChallenge()
    }

    override suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        requireLogin {
            challengeRemoteDataSource.getChallengeQuestions(challengeId)
        }

    override suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> = requireLogin {
        challengeRemoteDataSource.submitAnswers(answers)
    }

    override suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        requireLogin {
            challengeRemoteDataSource.hasUserParticipatedInChallenge(challengeId)
        }

    override suspend fun uploadAudio(file: File): Flow<Result<PodSpaceUploadFile>> {
        return challengeRemoteDataSource.uploadAudioToPodSpace(file)
    }
}

package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.ChallengeRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.domain.repositories.IChallengeRepository
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class ChallengeRepository
@Inject
constructor(
    override val storyPreferences: StoryPreferences,
    private val challengeRemoteDataSource: ChallengeRemoteDataSource,
) : BaseRepository, IChallengeRepository {

    override suspend fun getAllChallenges(pageSize: Int): Flow<PagingData<Challenge>> =
        challengeRemoteDataSource.getAllChallenges(pageSize).flow

    override suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> =
        challengeRemoteDataSource.getChallengeDetail(challengeId)

    override suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> =
        requireLogin {
            if (USE_TEMPORARY_QUESTION_MOCK) Result.Success(temporaryQuestions())
            else challengeRemoteDataSource.getChallengeQuestions(challengeId)
        }

    private fun temporaryQuestions(): List<ChallengeQuestion> = listOf(
        ChallengeQuestion(
            id = 1L,
            title = "در قصه «دال و دوستی درناها»، اسم شخصیت اصلی چی بود؟ فقط اسمش رو بنویس.",
            type = QuestionType.TEXT_BOX,
            validator = ChallengeQuestionValidator(minLength = 2, maxLength = 20, regex = "[آ-ی‌ ]+"),
        ),
        ChallengeQuestion(
            id = 2L,
            title = "اگه جای دال بودی، چطور با درناها دوست می‌شدی؟ توی چند جمله تعریف کن.",
            type = QuestionType.TEXT_AREA,
            validator = ChallengeQuestionValidator(minLength = 15, maxLength = 120),
        ),
        ChallengeQuestion(
            id = 3L,
            title = "اگه توی قصه چهار تا دوست به دال کمک کنن، چند تا دوست کنارش هستن؟ فقط عدد بنویس.",
            type = QuestionType.TEXT_BOX,
            validator = ChallengeQuestionValidator(minLength = 1, maxLength = 2, regex = "[۰-۹0-9]+"),
        ),
        ChallengeQuestion(
            id = 4L,
            title = "برای قصه «دال دال و کوه الوند» یه پایان تازه بساز. دال چطور می‌تونه به دوستش کمک کنه؟",
            type = QuestionType.TEXT_AREA,
            validator = ChallengeQuestionValidator(minLength = 20, maxLength = 500),
        ),
    )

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

private const val USE_TEMPORARY_QUESTION_MOCK = true

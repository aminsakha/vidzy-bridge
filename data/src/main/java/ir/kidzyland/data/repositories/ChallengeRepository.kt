package ir.kidzyland.data.repositories

import android.content.Context
import androidx.paging.PagingData
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.ChallengeRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionOption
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
    @ApplicationContext private val context: Context,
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
        /*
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
        ChallengeQuestion(
            id = 5L,
            title = "دال برای پیدا کردن راه خانه بهتره اول چه کار کنه؟ یک جواب رو انتخاب کن.",
            type = QuestionType.RADIO,
            imageUrl = "android.resource://${context.packageName}/${context.resources.getIdentifier("challenge_detail_footer", "drawable", context.packageName)}",
            options = listOf(
                "از دوستش کمک بخواد",
                "بدون فکر به راهش ادامه بده",
                "تنهایی توی جنگل پنهان بشه",
                "همون‌جا منتظر بمونه",
            ).mapIndexed { index, title ->
                QuestionOption(id = 501L + index, questionId = 5L, title = title, type = "RADIO", order = index)
            },
        ),
        ChallengeQuestion(
            id = 6L,
            title = "کدوم کارها به دوستی دال و درناها کمک می‌کنه؟ می‌تونی چند جواب رو انتخاب کنی.",
            type = QuestionType.CHECK_BOX,
            options = listOf(
                "گوش دادن به حرف همدیگه",
                "کمک کردن به دوست‌ها",
                "مهربون بودن",
                "تقسیم کردن خوراکی‌ها",
                "راست گفتن",
                "بازی کردن با همدیگه",
            ).mapIndexed { index, title ->
                QuestionOption(id = 601L + index, questionId = 6L, title = title, type = "CHECK_BOX", order = index)
            },
        ),
        */
        ChallengeQuestion(
            id = 7L,
            title = "دوست داری قصه بعدی توی کدوم تصویر اتفاق بیفته؟ می‌تونی چند تصویر رو انتخاب کنی.",
            type = QuestionType.IMAGE_CHOICE,
            options = listOf("parande1", "parande2", "parande3", "parande4").mapIndexed { index, seed ->
                QuestionOption(
                    id = 701L + index,
                    questionId = 7L,
                    title = "تصویر ${index + 1}",
                    type = "IMAGE_CHOICE",
                    order = index,
                    imageUrl = "https://api.dicebear.com/9.x/bottts/png?seed=$seed&size=512",
                )
            },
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

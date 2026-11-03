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
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.domain.repositories.IChallengeRepository
import kotlinx.coroutines.flow.Flow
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
        ChallengeQuestion(
            id = 1L,
            title = "در قصه «دال و دوستی درناها»، اسم شخصیت اصلی چی بود؟ فقط اسمش رو بنویس.",
            questionType = QuestionType.TEXT_BOX,
            validator = ChallengeQuestionValidator(minLength = 2, maxLength = 20, regex = "[آ-ی‌ ]+"),
        ),
        ChallengeQuestion(
            id = 2L,
            title = "اگه جای دال بودی، چطور با درناها دوست می‌شدی؟ توی چند جمله تعریف کن.",
            questionType = QuestionType.TEXT_AREA,
            validator = ChallengeQuestionValidator(minLength = 15, maxLength = 120),
        ),
        ChallengeQuestion(
            id = 3L,
            title = "اگه توی قصه چهار تا دوست به دال کمک کنن، چند تا دوست کنارش هستن؟ فقط عدد بنویس.",
            questionType = QuestionType.TEXT_BOX,
            validator = ChallengeQuestionValidator(minLength = 1, maxLength = 2, regex = "[۰-۹0-9]+"),
        ),
        ChallengeQuestion(
            id = 4L,
            title = "برای قصه «دال دال و کوه الوند» یه پایان تازه بساز. دال چطور می‌تونه به دوستش کمک کنه؟",
            questionType = QuestionType.TEXT_AREA,
            validator = ChallengeQuestionValidator(minLength = 20, maxLength = 500),
        ),
        ChallengeQuestion(
            id = 5L,
            title = "دال برای پیدا کردن راه خانه بهتره اول چه کار کنه؟ یک جواب رو انتخاب کن.",
            questionType = QuestionType.RADIO,
            imageUrl = "android.resource://${context.packageName}/drawable/challenge_detail_footer",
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
            questionType = QuestionType.CHECK_BOX,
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
        ChallengeQuestion(
            id = 7L,
            title = "کدوم تصویرها رو بیشتر دوست داری؟ می‌تونی چند تصویر رو انتخاب کنی.",
            questionType = QuestionType.IMAGE_CHOICE,
            options = listOf(
                "challenge_detail_footer" to "هدیه‌ها",
                "hands" to "دست‌های مهربون",
                "search_no_results" to "پرنده کنجکاو",
                "notif_small_icon" to "پرنده",
            ).mapIndexed { index, (image, title) ->
                QuestionOption(
                    id = 701L + index,
                    questionId = 7L,
                    title = title,
                    type = "IMAGE_CHOICE",
                    order = index,
                    imageUrl = "android.resource://${context.packageName}/drawable/$image",
                )
            },
        ),
        ChallengeQuestion(
            id = 8L,
            title = "یه پایان تازه برای قصه بنویس و فایلش رو برامون بفرست.",
            questionType = QuestionType.FILE,
            fileType = "DOCUMENT",
            maxFileSize = 15L * 1024,
            limitFileSize = true,
        ),
        ChallengeQuestion(
            id = 9L,
            title = "قصه‌ای که شنیدی رو با صدای قشنگ خودت برامون بفرست.",
            questionType = QuestionType.FILE,
            fileType = "MEDIA",
            maxFileSize = 15L * 1024,
            limitFileSize = true,
        ),
        ChallengeQuestion(
            id = 10L,
            title = "نقاشی شخصیت مورد علاقه‌ات رو بکش و عکسش رو برامون بفرست.",
            questionType = QuestionType.FILE,
            fileType = "IMAGE",
            maxFileSize = 15L * 1024,
            limitFileSize = true,
        ),
        ChallengeQuestion(
            id = 11L,
            title = "هر فایلی که برای این قصه آماده کردی رو برامون بفرست.",
            questionType = QuestionType.FILE,
            fileType = "ALL",
            maxFileSize = 15L * 1024,
            limitFileSize = true,
        ),
    )

    override suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> = requireLogin {
        challengeRemoteDataSource.submitAnswers(answers)
    }

    override suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> =
        requireLogin {
            challengeRemoteDataSource.hasUserParticipatedInChallenge(challengeId)
        }

    override fun uploadFile(uri: String, maxSizeBytes: Long, mimeTypes: List<String>): Flow<Result<PodSpaceUploadFile>> =
        challengeRemoteDataSource.uploadFileToPodSpace(uri, maxSizeBytes, mimeTypes)
}

private const val USE_TEMPORARY_QUESTION_MOCK = true

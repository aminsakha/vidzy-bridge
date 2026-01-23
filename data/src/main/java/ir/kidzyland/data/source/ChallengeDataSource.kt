package ir.kidzyland.data.source

import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.body.toBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Challenge
import ir.kidzyland.domain.models.ChallengeAnswer
import ir.kidzyland.domain.models.ChallengeQuestion
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.QuestionType
import ir.kidzyland.domain.usecases.UploadFileToPodSpaceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File
import javax.inject.Inject

class ChallengeDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val challengeApiService: ChallengeApiService,
    private val uploadFileToPodSpaceUseCase: UploadFileToPodSpaceUseCase
) : BaseDataSource {

    suspend fun getLastChallenge(): Result<Challenge> {
        return when(val response = challengeApiService.getAllChallenges(offset = 0, pageSize = 1)) {
            is NetworkResponse.Success -> {
                if (response.body.result.isNullOrEmpty())
                    return Result.Error(Error.EmptyResult)

                return Result.Success(response.body.result.map { it.toDomain() }.first())
            }
            else -> handleError(response)
        }
    }

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> {
        return when (val response = challengeApiService.getChallengeDetail(challengeId)) {
            is NetworkResponse.Success -> {
                if (response.body.singleResult == null)
                    return Result.Error(Error.EmptyResult)

                return Result.Success(response.body.singleResult.toDomain())
            }

            else -> handleError(response)
        }
    }

    suspend fun remindNextChallenge(): Result<String> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = challengeApiService.remindNextChallenge()) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.message ?: "")
            }

            else -> handleError(response)
        }
    }

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = challengeApiService.getChallengeQuestions(challengeId)) {
            is NetworkResponse.Success -> {
                val data = response.body.result?.map { it.toDomain() }
                if (data.isNullOrEmpty())
                    return Result.Error(Error.EmptyResult)

                val isFileTypeNotValid = data.any { it.type == QuestionType.FILE } && data.size > 1

                if (isFileTypeNotValid)
                    return Result.Error(Error.NotFound)

                return Result.Success(response.body.result.map { it.toDomain() })
            }

            else -> handleError(response)
        }
    }

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        val data = answers.toBody()

        return when (val response = challengeApiService.submitChallengeAnswer(data)) {
            is NetworkResponse.Success -> {

                return Result.Success(response.body.message ?: "")
            }

            else -> handleError(response)
        }
    }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response =
            challengeApiService.hasUserParticipatedInChallenge(challengeId)) {
            is NetworkResponse.Success -> {
                val data = response.body.singleResult
                if (data == null)
                    return Result.Error(Error.NotFound)

                return Result.Success(data)
            }

            else -> handleError(response)
        }
    }

    fun uploadAudioToPodSpace(video: File?): Flow<Result<PodSpaceUploadFile>> = flow {

        val userGroupHashResult = challengeApiService.getVerificationFolderHash()
        val userGroupHash = if (userGroupHashResult is NetworkResponse.Success) {
            userGroupHashResult.body.singleResult
        } else {
            null
        }

        if (userGroupHash.isNullOrEmpty()) {
            emit(Result.Error(Error.UploadFileError(500, "UploadUserGroupHashNotFound")))
            return@flow
        }

        uploadFileToPodSpaceUseCase(video, userGroupHash).collect { result -> emit(result) }
    }


}
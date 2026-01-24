package ir.kidzyland.data.source

import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.body.toBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapFirstOrError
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

        return challengeApiService.getAllChallenges(offset = 0, pageSize = 1).mapFirstOrError(
            getList = { it.result },
            mapOne = { it.toDomain() },
            emptyError = Error.EmptyResult,
        )
    }

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> {
        return challengeApiService.getChallengeDetail(challengeId).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it.toDomain() },
            nullError = Error.EmptyResult,
        )
    }

    suspend fun remindNextChallenge(): Result<String> {
        return requireLogin {
            challengeApiService.remindNextChallenge().mapEntityOrError(
                getOne = { it.message ?: "" },
                mapOne = { it }
            )
        }
    }

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> {
        return requireLogin {
            challengeApiService.getChallengeQuestions(challengeId).mapEntitiesOrError(
                getList = {
                    val data = it.result?.map { item -> item.toDomain() }
                    val isFileTypeNotValid =
                        data?.any { item -> item.type == QuestionType.FILE } ?: false && data.size > 1
                    return@mapEntitiesOrError if (isFileTypeNotValid) {
                        emptyList()
                    } else {
                        it.result
                    }
                },
                mapItem = { it.toDomain() },
                emptyError = Error.EmptyResult,
            )
        }
    }

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> {
        return requireLogin {
            val data = answers.toBody()
            challengeApiService.submitChallengeAnswer(data).mapEntityOrError(
                getOne = { it.message ?: "" },
                mapOne = { it }
            )
        }
    }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> {
        return requireLogin {
            challengeApiService.hasUserParticipatedInChallenge(challengeId).mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
            )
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
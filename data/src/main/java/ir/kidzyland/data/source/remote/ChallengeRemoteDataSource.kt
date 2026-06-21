package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.models.body.toBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.challenge.toDomain
import ir.kidzyland.data.podspace.PodSpaceRemoteDataSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

@Singleton
class ChallengeRemoteDataSource
@Inject
constructor(
    private val challengeApiService: ChallengeApiService,
    private val podSpaceRemoteDataSource: PodSpaceRemoteDataSource,
) {

    suspend fun getActiveChallenge(): Result<Challenge> {
        return challengeApiService
            .getActiveChallenge()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult,
            )
    }

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> {
        return challengeApiService
            .getChallengeDetail(challengeId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult,
            )
    }

    suspend fun remindNextChallenge(): Result<String> {
        return challengeApiService
            .remindNextChallenge()
            .mapEntityOrError(getOne = { it.message ?: "" }, mapOne = { it })
    }

    suspend fun getChallengeQuestions(challengeId: Long): Result<List<ChallengeQuestion>> {
        val result =
            challengeApiService
                .getChallengeQuestions(challengeId)
                .mapEntitiesOrError(
                    getList = { it.result },
                    mapItem = { it.toDomain() },
                    emptyError = Error.EmptyResult,
                )

        return when (result) {
            is Result.Success -> {
                val list = result.data
                if (list.any { it.type == QuestionType.FILE } && list.size > 1) {
                    Result.Error(error = Error.EmptyResult)
                } else {
                    result
                }
            }

            is Result.Error -> result
        }
    }

    suspend fun submitAnswers(answers: ChallengeAnswer): Result<String> {
        val data = answers.toBody()
        return challengeApiService
            .submitChallengeAnswer(data)
            .mapEntityOrError(getOne = { it.message ?: "" }, mapOne = { it })
    }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> {
        return challengeApiService
            .hasUserParticipatedInChallenge(challengeId)
            .mapEntityOrError(getOne = { it.singleResult }, mapOne = { it })
    }

    fun uploadAudioToPodSpace(video: File?): Flow<Result<PodSpaceUploadFile>> = flow {
        val userGroupHashResult = challengeApiService.getVerificationFolderHash()
        val userGroupHash =
            if (userGroupHashResult is NetworkResponse.Success) {
                userGroupHashResult.body.singleResult
            } else {
                null
            }

        if (userGroupHash.isNullOrEmpty()) {
            emit(Result.Error(Error.UploadFileError(500, "UploadUserGroupHashNotFound")))
            return@flow
        }

        podSpaceRemoteDataSource.uploadFileToPodSpace(video, userGroupHash).collect { result ->
            emit(result)
        }
    }
}

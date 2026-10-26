package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.models.body.toBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.challenge.toDomain
import ir.kidzyland.data.podspace.PodSpaceRemoteDataSource
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.paging.OffsetPagingSource
import ir.kidzyland.data.util.mapEntitiesAllowEmpty
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.models.challenge.QuestionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRemoteDataSource
@Inject
constructor(
    private val challengeApiService: ChallengeApiService,
    private val podSpaceRemoteDataSource: PodSpaceRemoteDataSource,
) {
    private val challenges = ConcurrentHashMap<Long, Challenge>()

    fun getAllChallenges(pageSize: Int): Pager<Int, Challenge> =
        Pager(
            config = PagingConfig(
                pageSize = pageSize,
                prefetchDistance = 2,
                initialLoadSize = pageSize,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                OffsetPagingSource(
                    loadPage = { offset, size ->
                        val response = challengeApiService.getAllChallenges(
                            offset = offset.toString(),
                            size = size.toString(),
                        )
                        if (response is NetworkResponse.Success && response.body.hasError) {
                            Result.Error(Error.ServerError(response.body.message.orEmpty()))
                        } else {
                            response.mapEntitiesAllowEmpty(
                                getList = { it.result },
                                mapItem = { it.toDomain(RuntimeConfig.env.imageBaseUrl) },
                            ).also { result ->
                                if (result is Result.Success) {
                                    result.data.forEach { challenges[it.entityId] = it }
                                }
                            }
                        }
                    },
                )
            },
        )

    suspend fun getChallengeDetail(challengeId: Long): Result<Challenge> {
        challenges[challengeId]?.let { return Result.Success(it) }
        val response = challengeApiService.getChallengeDetail(challengeId)
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.ServerError(response.body.message.orEmpty()))
        }
        return response.mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it.toDomain(RuntimeConfig.env.imageBaseUrl) },
            nullError = Error.EmptyResult,
        ).also { result ->
            if (result is Result.Success) challenges[challengeId] = result.data
        }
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
        val response = challengeApiService.hasUserParticipatedInChallenge(challengeId)
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.ServerError(response.body.message.orEmpty()))
        }
        return response.mapEntityOrError(getOne = { it.singleResult }, mapOne = { it })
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

package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.ChallengeApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.toBody
import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.paging.GetAllChallengePagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeAnswer
import ir.vidzy.domain.model.ChallengeQuestion
import javax.inject.Inject

class ChallengeDataSource @Inject constructor(
    private val challengeApiService: ChallengeApiService,
    private val preferences: VidzyPreferences
) {

    suspend fun getChallengeBanner(marketType: String): Result<String> {
        return when (val response = challengeApiService.getChallengeBanner(marketType)) {
            is NetworkResponse.Success -> {
                if (response.body.result.isNullOrEmpty())
                    return Result.Error(Error.EmptyResult)

                if (response.body.result[0].challengesHeaderImage.isNullOrEmpty())
                    return Result.Error(Error.EmptyResult)

                return Result.Success(response.body.result[0].challengesHeaderImage!!)
            }

            else -> handleError(response)
        }
    }

    fun getAllChallenges(pageSize: Int): Pager<Int, Challenge> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { GetAllChallengePagingSource(challengeApiService) }
        )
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
        if (!preferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = challengeApiService.remindNextChallenge()) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.message ?: "")
            }

            else -> handleError(response)
        }
    }

    suspend fun getChallengeQuestions(challengeId: Long): Result<ChallengeQuestion> {
        if (!preferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = challengeApiService.getChallengeQuestions(challengeId)) {
            is NetworkResponse.Success -> {
                if (response.body.singleResult == null)
                    return Result.Error(Error.EmptyResult)

                if (response.body.singleResult.questions.isEmpty())
                    return Result.Error(Error.EmptyResult)

                return Result.Success(response.body.singleResult.toDomain())
            }

            else -> handleError(response)
        }
    }

    suspend fun registerAnswers(answers: ChallengeAnswer): Result<String> {
        if (!preferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        val data = answers.toBody()

        return when (val response = challengeApiService.registerChallengeAnswer(data)) {
            is NetworkResponse.Success -> {

                return Result.Success(response.body.message ?: "")
            }

            else -> handleError(response)
        }
    }

    suspend fun hasUserParticipatedInChallenge(challengeId: Long): Result<Boolean> {
        if (!preferences.isUserLoggedIn())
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

    fun <T : Any> handleError(response: GenericResponse<T>) = when (response) {
        is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
        is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
        is NetworkResponse.SuccessWithOutBody -> Result.Error(Error.EmptyResult)
        else -> Result.Error(Error.Unknown)
    }
}
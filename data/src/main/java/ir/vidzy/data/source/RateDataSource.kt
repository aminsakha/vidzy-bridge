package ir.vidzy.data.source

import ir.kidzy.logger.Logger
import ir.vidzy.data.api.RateApiService
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import java.util.Date
import javax.inject.Inject

class RateDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val rateApiService: RateApiService
) {

    // 20 days interval
    private val DONT_SHOW_INTERVAL: Long = 259200000

    // 3 days interval
    private val REMEMBER_ME_INTERVAL: Long = 1728000000

    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> {
        if (!vidzyPreferences.isUserLoggedIn()) {
            return Result.Error(Error.NotFound)
        }
        if (dontShowConditionPassed())
            return Result.Error(Error.Unknown)

        if (rememberMeConditionPassed())
            return Result.Error(Error.Unknown)

        return when (val response = rateApiService.isUserAllowedToRate(marketType)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { isAllowed ->
                    Result.Success(isAllowed)
                } ?: kotlin.run {
                    Result.Success(false)
                }
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun setRememberMeDate(newDate: Date) {
        vidzyPreferences.rememberMeDateRate = newDate.time
    }

    fun setDontShowDate(newDate: Date) {
        vidzyPreferences.dontShowDateRate = newDate.time
    }

    private fun dontShowConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "dontShowConditionPassed : ${vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL > System.currentTimeMillis()
    }

    private fun rememberMeConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "rememberMeConditionPassed : ${vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL > System.currentTimeMillis()
    }

}
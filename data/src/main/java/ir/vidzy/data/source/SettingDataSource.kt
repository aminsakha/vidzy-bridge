package ir.vidzy.data.source

import android.util.Log
import ir.kidzy.logger.Logger
import ir.vidzy.data.api.SettingApiService
import ir.vidzy.data.mappers.toData
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SettingDataSource @Inject constructor(
    private val settingApiService: SettingApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun getUserSetting(): Result<UserSetting> {
        return when (val response = settingApiService.getUserSetting()) {
            is NetworkResponse.Success -> {
                Log.d("getUserSetting", " getUserSetting Success ")
                response.body.singleResult?.let {
                    setSettingPassword(it.password)
                    vidzyPreferences.firstTimeIsGotParentSetting = true
                    it.inAppPresenceLimitationHourPerDay?.let { limitedWatchTimeInMinutes ->
                        setWholeUsageTime(limitedWatchTimeInMinutes.toLong())
                        setUsageTimerStatus(limitedWatchTimeInMinutes > 0)
                    } ?: kotlin.run {
                        setUsageTimerStatus(false)
                    }
                    Result.Success(it.toDomain())
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Log.d("getUserSetting", "  e m : ${response.body?.getErrorMessage()} ")
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun checkFirstTimeGettingPatentSetting() {
        Logger.d("getUserSetting", "con 1 : ${vidzyPreferences.isUserLoggedIn()}")
        Logger.d("getUserSetting", "con 2 : ${!vidzyPreferences.firstTimeIsGotParentSetting}")
        if (vidzyPreferences.isUserLoggedIn() && !vidzyPreferences.firstTimeIsGotParentSetting) {
            getUserSetting()
        }
    }

    private fun setSettingPassword(settingPassword: String?) {
        vidzyPreferences.parentPassword = settingPassword
    }

    fun isSetPassword(): Boolean = !vidzyPreferences.parentPassword.isNullOrEmpty()

    suspend fun forgetSettingPassword(): Result<Unit> {
        return vidzyPreferences.userPhoneNumber?.let {
            when (val response =
                settingApiService.forgetSettingPassword(it)) {
                is NetworkResponse.Success -> {
                    Result.Success(Unit)
                }

                else -> {
                    Result.Error(Error.Unknown)
                }
            }
        } ?: kotlin.run {
            Result.Error(Error.Unknown)
        }
    }

    fun checkSettingPassword(password: String): Boolean =
        password == vidzyPreferences.parentPassword

    suspend fun saveSettingChanges(userSetting: UserSetting): Result<UserSetting> {
        return when (val response = settingApiService.saveSettingChanges(
            userSetting.toData()
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSettingPassword(userSetting.password)
                    userSetting.inAppPresenceLimitationHourPerDay?.let { limitedWatchTimeInMinutes ->
                        setWholeUsageTime(limitedWatchTimeInMinutes.toLong())
                        setUsageTimerStatus(limitedWatchTimeInMinutes > 0)
                    } ?: kotlin.run {
                        setUsageTimerStatus(false)
                    }
                    Result.Success(response.body.singleResult.toDomain())
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Log.d("getUserSetting", "  e m : ${response.body?.getErrorMessage()} ")
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

    fun getSettingPassword(): String {
        return vidzyPreferences.parentPassword?.let {
            it
        } ?: kotlin.run {
            ""
        }
    }

    fun usageTimerIsActive(): Boolean = /*vidzyPreferences.usageTimerIsActive*/false

    private fun setUsageTimerStatus(isActive: Boolean) {
        vidzyPreferences.usageTimerIsActive = isActive
        if (!isActive) {
            vidzyPreferences.usedUsageTime = 0
        }
    }

    private fun setWholeUsageTime(time: Long) {
        vidzyPreferences.wholeUsageTime = time * 3600
    }


    fun getUsedUsageTime(): Long = vidzyPreferences.usedUsageTime

    fun getWholeUsageTime(): Long = vidzyPreferences.wholeUsageTime

    fun calculateUsedUsageTime(usageTime: Long) {
        if (usageTimerIsActive() && isPermittedToUseApp()) {
            val usedTime = vidzyPreferences.usedUsageTime
            vidzyPreferences.usedUsageTime = usedTime + usageTime
            Logger.d("timerLog", "lastSaveUsageTimeDate is :  saved !! ")
            vidzyPreferences.lastSaveUsageTimeDate = System.currentTimeMillis() / 1000
        }
    }

    private fun getLastSaveUsageTimeDate() = vidzyPreferences.lastSaveUsageTimeDate


    fun isPermittedToUseApp(): Boolean {
        val lastSavedTime = getLastSaveUsageTimeDate()
        val currentTime = System.currentTimeMillis() / 1000
        val days = TimeUnit.DAYS.convert(currentTime - lastSavedTime, TimeUnit.SECONDS)
        Logger.d("timerLog", "currentTime is :  $currentTime" + "lastSavedTime is : $lastSavedTime")
        Logger.d("timerLog", "days is :  $days")
        if (days > 0) {
            vidzyPreferences.usedUsageTime = 0
        }
        return !usageTimerIsActive() || (usageTimerIsActive() && getWholeUsageTime() - getUsedUsageTime() > 0)
    }

}
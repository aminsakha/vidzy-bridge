package ir.vidzy.data.source

import android.util.Log
import ir.vidzy.data.api.SettingApiService
import ir.vidzy.data.mappers.toData
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import javax.inject.Inject

class SettingDataSource @Inject constructor(
    private val settingApiService: SettingApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun getUserSetting(): Result<UserSetting> {
        return when (val response = settingApiService.getUserSetting()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSettingPassword(it.password)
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

    suspend fun saveSettingChanges(userSetting: UserSetting): Result<String> {
        Log.d("javad", "saveSettingChanges: ")
        return when (val response = settingApiService.saveSettingChanges(
            userSetting.toData()
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSettingPassword(userSetting.password)
                    Result.Success(it)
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
}
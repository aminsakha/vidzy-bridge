package ir.kidzyland.data.source.remote

import android.util.Log
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.body.GuestPlayBody
import ir.kidzyland.data.models.body.UpdateMetaDataBody
import ir.kidzyland.data.models.response.AvatarItem
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) {

    /**
     * Send accessToken to the api and get user profile data
     *
     * @param accessToken Received from requestSSOTokenAndGetUser api
     *
     */
    suspend fun getUserProfile(): Result<User> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return cachedProfileDataSource.saveUserProfile(it.nickname, it.age, it.avatar)
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }



    suspend fun updateProfile(userDAO: UserDAO): Result<Unit> {
        val user = userDAO.getUser()
        user?.let { userEntity ->
            return when (val response = profileApiService.getUserMetaData()) {
                is NetworkResponse.Success -> {
                    //override user data with meta data values
                    response.body.singleResult?.let { user ->
                        userEntity.nickName = user.nickname
                        userEntity.age = user.age
                        userEntity.picture = user.avatar
                        userDAO.saveUser(userEntity)
                    }
                    return Result.Success(Unit)
                }

                is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
                is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
                is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
                else -> Result.Error(Error.Unknown)
            }
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }

    }

    suspend fun updateProfile(
        newName: String,
        newAge: Int,
        newAvatar: String?,
        userDAO: UserDAO
    ): Result<Unit> {
        val user = userDAO.getUser()
        user?.let {
            return when (val response = profileApiService.updateUserMetaData(
                UpdateMetaDataBody(
                    newAge,
                    newName,
                    newAvatar
                )
            )) {
                is NetworkResponse.Success -> {
                    //override user data with meta data values
                    it.nickName = newName
                    it.age = newAge
                    it.picture = newAvatar
                    userDAO.saveUser(user)
                    return Result.Success(Unit)
                }

                is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
                is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
                is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
                else -> Result.Error(Error.Unknown)
            }
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }

    }

    suspend fun getAvatars(): Result<List<AvatarCategory>> {
        return when (val response = profileApiService.getAvatars()) {
            is NetworkResponse.Success -> {
                val avatars = response.body.result
                avatars?.let {
                    val avatarList = it.map { avatarCat -> avatarCat.toDomain() }
                    cachedProfileDataSource.saveAvatars(avatarList)
                    return Result.Success(avatarList)
                } ?: kotlin.run {
                    return Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getAvatarsListForGuest(): Result<List<Avatar>> {
        return when (val response = profileApiService.getAvatarsForGuest()) {
            is NetworkResponse.Success -> {
                val avatarsList = response.body.result
                val avatars: MutableList<AvatarItem> = avatarsList
                    ?.flatMap { it.avatars }
                    ?.toMutableList()
                    ?: mutableListOf()

                return Result.Success(avatars.map { it.toDomain() })
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }

    }

    suspend fun addGuestPlayedStory(
        deviceId: String
    ): Result<Boolean> {
        Log.d("COUNTER", "addGuestPlayedStory  $deviceId")
        when (val response = profileApiService.addGuestPlayedStory(GuestPlayBody(deviceId))) {

            is NetworkResponse.Success -> {
                Log.d("COUNTER", "response ==> ${response.body.singleResult?.isSuccess}")

                return Result.Success(response.body.singleResult?.isSuccess == true)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }

            is NetworkResponse.AuthenticationError -> {
                return Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun askForGuestCredit(
        deviceId: String
    ): Result<GuestCredit> {

        Log.d("ADVERTISING", "askForGuestCredit  $deviceId")

        when (val response = profileApiService.askForGuestCredit(deviceId)) {
            is NetworkResponse.Success -> {

                Log.d("COUNTER", "ask response ==> ${response.body.singleResult?.listenCount}")

                return response.body.singleResult?.let {
                    Result.Success(it.toDomain())
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }

            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }

            is NetworkResponse.AuthenticationError -> {
                return Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }
}
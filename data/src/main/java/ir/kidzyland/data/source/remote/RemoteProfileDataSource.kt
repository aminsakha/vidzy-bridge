package ir.kidzyland.data.source.remote

import android.util.Log
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.body.GuestPlayBody
import ir.kidzyland.data.models.body.UpdateMetaDataBody
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.AvatarItem
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
                response.body.entity?.let {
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


    /**
     * Send accessToken to the api and get user meta data
     *
     * @param userEntity
     *
     */
    suspend fun getUserMetaData(userEntity: UserEntity, userDAO: UserDAO): Result<User> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                //override user data with meta data values
                response.body.entity?.let {
                    userEntity.nickName = it.nickname
                    userEntity.age = it.age
                    userEntity.picture = it.avatar
                } ?: kotlin.run {
                    val savedUserEntity = userDAO.getUser()
                    savedUserEntity?.let {
                        // send save user meta data to the backend
                        userEntity.nickName = savedUserEntity.nickName
                        userEntity.age = savedUserEntity.age
                        userEntity.picture = savedUserEntity.picture

                        CoroutineScope(Dispatchers.IO).launch {
                            updateProfile(
                                savedUserEntity.nickName!!,
                                savedUserEntity.age!!,
                                savedUserEntity.picture,
                                userDAO
                            )
                        }
                    } ?: kotlin.run {
                        userEntity.nickName = ""
                        userEntity.age = 0
                        userEntity.picture = ""
                    }
                }
                userDAO.saveUser(userEntity)
                return Result.Success(userEntity.toDomain())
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
                    response.body.entity?.let { user ->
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
                val avatars = response.body.entities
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
                val avatarsList = response.body.entities
                avatarsList?.let {
                    val avatars: MutableList<AvatarItem> = mutableListOf()
                    it.forEach { cat ->
                        try {
                            avatars.addAll(cat.avatars.subList(0, 3).toMutableList())
                        } catch (e: Exception) {
                        }
                    }
                    return Result.Success(avatars.map { it.toDomain() })
                } ?: kotlin.run {
                    return Result.Success(arrayListOf())
                }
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
        Log.d("COUNTER","addGuestPlayedStory  $deviceId")
         when (val response = profileApiService.addGuestPlayedStory(GuestPlayBody(deviceId))) {

            is NetworkResponse.Success -> {
                Log.d("COUNTER", "response ==> ${response.body.isSuccess}")

                return    Result.Success(response.body.isSuccess)
            }

            is NetworkResponse.ApiError -> {
                return   Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }

            is NetworkResponse.AuthenticationError -> {
                return   Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                return   Result.Error(Error.Internet)
            }

            else -> {
                return   Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun askForGuestCredit(
        deviceId: String
    ): Result<GuestCredit> {

        Log.d("ADVERTISING","askForGuestCredit  $deviceId")

        when (val response = profileApiService.askForGuestCredit(deviceId)) {
            is NetworkResponse.Success -> {

                Log.d("COUNTER", "ask response ==> ${response.body.listenCount}")

                return   Result.Success(response.body.toDomain())
            }

            is NetworkResponse.ApiError -> {
                return   Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }

            is NetworkResponse.AuthenticationError -> {
                return   Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                return   Result.Error(Error.Internet)
            }

            else -> {
                return   Result.Error(Error.Unknown)
            }
        }
    }
}
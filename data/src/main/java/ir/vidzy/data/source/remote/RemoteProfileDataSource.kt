package ir.vidzy.data.source.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.UpdateMetaDataBody
import ir.vidzy.data.model.response.AvatarItem
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val userDAO: UserDAO,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) {


    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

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
                    it.avatar = newAvatar
                    userDAO.saveUser(user)
                    return Result.Success(Unit)
                }
                is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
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
                    return Result.Error(Error.Unknown)
                }
            }
            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getAvatarsListForGuest(): Result<List<Avatar>> {
        return when (val response = profileApiService.getAvatars()) {
            is NetworkResponse.Success -> {
                val avatarsCategory = response.body.result
                avatarsCategory?.let { avatarCats ->
                    val avatars: MutableList<AvatarItem> = mutableListOf()
                    avatarCats.forEach {
                        try {
                            avatars.addAll(it.avatars.subList(0, 3).toMutableList())
                        } catch (e: Exception) {
                        }
                    }
                    return Result.Success(avatars.map { avatarList -> avatarList.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.Unknown)
                }
            }
            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }

    }

    suspend fun getRemoteProfile(): Boolean {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                //override user data with meta data values
                response.body.singleResult?.let { metaData ->
                    return updateLocalUser(
                        metaData.nickname!!,
                        age = metaData.age,
                        avatar = metaData.avatar
                    )
                }
                return false
            }
            else -> false
        }
    }

    private suspend fun updateLocalUser(nickName: String, age: Int?, avatar: String?): Boolean {
        return userDAO.updateUser(nickName, age, avatar) > -1
    }

}
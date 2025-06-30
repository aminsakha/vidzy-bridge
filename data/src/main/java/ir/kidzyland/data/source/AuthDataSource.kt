package ir.kidzyland.data.source


import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.ChildLoginBody
import ir.kidzyland.data.models.body.CreateChildBody
import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.body.RequestOTPBodyForParent
import ir.kidzyland.data.models.body.UpdateMetaDataBody
import ir.kidzyland.data.models.body.VerifyOtpForParentBody
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.ParentTokens
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val cacher: Cacher,
    private val storyPref: StoryPreferences,
    private val eventManager: EventManager
) {

    fun getSavedMobileNumber(): String? = storyPref.loggedInMobileNumber

    suspend fun getMyChildren(parentToken: String, mobileNumber: String): Result<List<Child>> {
        // Check for tester mobile number
        if (mobileNumber == BuildConfig.TESTER_MOBILE_NUMBER) {
            // get user access token
            when (val response =
                authApiService.refreshToken(RefreshTokenBody(BuildConfig.TESTER_REFRESH_TOKEN))) {
                is NetworkResponse.Success -> {
                    response.body.let { tokenResponse ->
                        storyPref.updateToken(
                            tokenResponse.singleResult?.accessToken,
                            BuildConfig.TESTER_REFRESH_TOKEN,
                        )
                        val userEntity = UserEntity(
                            BuildConfig.TESTER_USER_ID.toLong(),
                            BuildConfig.TESTER_SSO_ID,
                            tokenResponse.singleResult?.accessToken,
                            BuildConfig.TESTER_USERNAME,
                            null,
                            null,
                            null,
                            null,
                            0
                        )
                        getProfile(userEntity)
                        return Result.Error(Error.TestUser)
                    }
                }

                else -> {
                    return Result.Error(Error.Unknown)
                }
            }
        }

        return when (val response = authApiService.getMyChildren(parentToken, isOwner = true)) {
            is NetworkResponse.Success -> {
                val children = response.body.result
                return children?.let {
                    Result.Success(it.map { item -> item.toDomain() })
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Request to send a code to user's mobile number
     *
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun requestOTPForParent(mobileNumber: String): Result<Int> {
        return when (val response =
            authApiService.requestOTPForParent(
                RequestOTPBodyForParent(
                    mobileNumber = mobileNumber
                )
            )) {
            is NetworkResponse.Success -> {
                storyPref.keyId = response.body.singleResult?.keyId
                val expireInSecond = response.body.singleResult?.expires_in
                Result.Success(expireInSecond ?: 120)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun createChild(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        deviceId: String,
        nickname: String,
        avatar: String?,
        age: Int
    ): Result<Unit> {
        val keyId = storyPref.keyId!!
        return when (val response =
            authApiService.createChild(
                parentToken,
                CreateChildBody(mobileNumber, deviceId, "", keyId, age, nickname, avatar, 1)
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    storyPref.apply {
                        loggedInMobileNumber = mobileNumber
                        updateToken(it?.accessToken, it?.refreshToken)
                    }
                    val userEntity = it?.toDomain()?.toEntity()
                    eventManager.signupAsDependentUser()
                    //override user data with meta data values
                    userEntity?.nickName = it?.nickname
                    userEntity?.age = it?.age ?: 0
                    userEntity?.picture = it?.avatar
                    userEntity?.let {
                        saveUserInDatabase(userEntity)
                    }
                    return Result.Success(Unit)
                }

            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<ParentTokens> {
        // get key id from preferences
        val keyId = storyPref.keyId!!
        return when (val response =
            authApiService.verifyOtpForParent(
                VerifyOtpForParentBody(
                    code = code,
                    keyId = keyId,
                    mobileNumber = mobileNumber
                )
            )) {
            is NetworkResponse.Success -> {
                Result.Success(
                    ParentTokens(
                        response.body.singleResult?.accessToken,
                        response.body.singleResult?.idToken
                    )
                )
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.ServerError("کد وارد شده اشتباه است یا منقضی شده است"))
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Confirm OTP code and Login user
     *
     * @param idToken of parent that get from verifyOptForParent api
     * @param mobileNumber parent mobile number
     *
     */
    suspend fun childLogin(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        ssoId: Long,
        deviceId: String,
    ): Result<Unit> {
        // get key id from preferences
        val keyId = storyPref.keyId!!
        return when (val response =
            authApiService.childLogin(
                ChildLoginBody(
                    mobile = mobileNumber,
                    keyId = keyId,
                    childSSOId = ssoId,
                    deviceId = deviceId,
                    parentIdToken = idToken
                )
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    storyPref.apply {
                        loggedInMobileNumber = mobileNumber
                        updateToken(
                            it?.accessToken,
                            it?.refreshToken
                        )
                    }
                    val userEntity = it?.toDomain()?.toEntity()
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    getProfile(userEntity)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    private suspend fun getProfile(userEntity: UserEntity?): Result<Unit> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                eventManager.loginAsDependentUser()
                //override user data with meta data values
                response.body.singleResult?.let { metaData ->
                    userEntity?.nickName = metaData.nickname
                    userEntity?.age = metaData.age ?: 0
                    userEntity?.picture = metaData.avatar
                }
                userEntity?.let {
                    saveUserInDatabase(userEntity)
                }
                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                eventManager.userLoginError()
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                eventManager.userLoginError()
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                eventManager.userLoginError()
                Result.Error(Error.Internet)
            }

            else -> {
                eventManager.userLoginError()
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun updateProfile(
        userEntity: UserEntity,
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Unit> {
        return when (val response = profileApiService.updateUserMetaData(
            UpdateMetaDataBody(
                age = newAge,
                nickname = newName,
                avatar = newAvatar
            )
        )) {
            is NetworkResponse.Success -> {
                eventManager.signupAsDependentUser()
                Logger.d("updateProfile : nickName =  $newName")
                Logger.d("updateProfile : age =  $newAge")
                Logger.d("updateProfile : avatar =  $newAvatar")
                //override user data with meta data values
                userEntity.nickName = newName
                userEntity.age = newAge
                userEntity.picture = newAvatar
                saveUserInDatabase(userEntity)
                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                eventManager.userSignUpError()
                Result.Error(Error.ServerError(response.body.getErrorMessage()))

            }

            is NetworkResponse.AuthenticationError -> {
                eventManager.userSignUpError()
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                eventManager.userSignUpError()
                Result.Error(Error.Internet)
            }

            else -> {
                eventManager.userSignUpError()
                Result.Error(Error.Unknown)
            }
        }
    }


    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(): Result<Unit> {

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (storyPref.refreshToken!! == BuildConfig.TESTER_REFRESH_TOKEN) {
            afterLogOutWorks()
            return Result.Success(Unit)
        }

        val accessToken = storyPref.userToken
        val refreshToken = storyPref.refreshToken

        refreshToken?.let {
            return when (val response =
                profileApiService.revokeToken(accessToken ?: "", refreshToken)) {
                is NetworkResponse.Success -> {
                    afterLogOutWorks()
                    return Result.Success(Unit)
                }

                is NetworkResponse.ApiError -> {
                    Result.Error(Error.ServerError(response.body.getErrorMessage()))
                }

                is NetworkResponse.AuthenticationError -> {
                    Result.Error(Error.TokenExpired)
                }

                is NetworkResponse.NetworkError -> {
                    Result.Error(Error.Internet)
                }

                else -> {
                    Result.Error(Error.Unknown)
                }
            }
        } ?: run {
            afterLogOutWorks()
            return Result.Success(Unit)
        }
    }

    private suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        storyPref.clearAll()
        cacher.clearDiskCache()
    }

    /**
     * save user in database after successful login
     */
    private suspend fun saveUserInDatabase(userEntity: UserEntity) {
        //first remove old user data then save new user
        userDAO.removeTable()
        userDAO.saveUser(userEntity)
    }

}
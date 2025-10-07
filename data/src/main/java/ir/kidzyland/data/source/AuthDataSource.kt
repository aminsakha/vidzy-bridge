package ir.kidzyland.data.source


import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.ChildLoginBody
import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.body.RequestOTPBodyForParent
import ir.kidzyland.data.models.body.VerifyOtpForParentBody
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.ParentTokens
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val cacher: Cacher,
    private val storyPreferences: StoryPreferences,
    private val eventManager: EventManager
) {

    private var verifyOtpForParentBody: VerifyOtpForParentResponse? = null

    fun getSavedMobileNumber(): String? = storyPreferences.loggedInMobileNumber

    suspend fun getAuthorizedChildren(isLoginProcess: Boolean): Result<List<User>> {
        val mobileNumber = getSavedMobileNumber()
        val parentAccessToken = if (isLoginProcess) {
            verifyOtpForParentBody?.accessToken
        } else {
            storyPreferences.userToken
        }


        // Check for tester mobile number
        if (mobileNumber == BuildConfig.TESTER_MOBILE_NUMBER) {
            loginWithTestNumber(mobileNumber)
        }

        return parentAccessToken?.let {
            when (val response =
                authApiService.getAuthorizedChildren(
                    accessToken = it
                )) {
                is NetworkResponse.Success -> {
                    val children = response.body.result
                    return children?.let {
                        if (children.isEmpty()) {

                            storyPreferences.loggedInMobileNumber = mobileNumber

                            //execute only in login process
                            if (isLoginProcess) {
                                verifyOtpForParentBody?.let {
                                    saveUserInDatabase(it.toEntity(mobileNumber))
                                    storyPreferences.updateToken(
                                        it.accessToken,
                                        it.refreshToken
                                    )
                                }
                            }
                        }
                        Result.Success(it.map { item -> item.toDomain(false) })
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
        } ?: Result.Error(Error.NotLoggedIn)
    }

    private suspend fun loginWithTestNumber(mobileNumber: String?): Result<List<User>> {

        // get user access token
        when (val response =
            authApiService.refreshToken(BuildConfig.TESTER_REFRESH_TOKEN)) {
            is NetworkResponse.Success -> {
                response.body.let { tokenResponse ->
                    storyPreferences.updateToken(
                        tokenResponse.singleResult?.accessToken,
                        BuildConfig.TESTER_REFRESH_TOKEN,
                    )
                    val userEntity = UserEntity(
                        BuildConfig.TESTER_USER_ID.toLong(),
                        BuildConfig.TESTER_SSO_ID,
                        tokenResponse.singleResult?.accessToken,
                        BuildConfig.TESTER_USERNAME,
                        0,
                        0,
                        isAuthorized = false,
                        isChild = false,
                        phoneNumber = mobileNumber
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

    /**
     * refresh token
     */

    fun getToken() = storyPreferences.userToken

    suspend fun refreshToken(): Result<String> {
        if (storyPreferences.refreshToken.isNullOrEmpty()) {
            return Result.Error(Error.Unknown)
        }

        return when (
            val response =
                storyPreferences.refreshToken?.let { authApiService.refreshToken(it) }
        ) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    storyPreferences.apply {
                        updateToken(it?.accessToken, it?.refreshToken)
                    }
                    return it?.let {
                        Result.Success(it.accessToken)
                    } ?: kotlin.run {
                        Result.Error(Error.EmptyResult)
                    }


                }
            }

            else -> {
                Result.Error(Error.NotLoggedIn)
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
                storyPreferences.keyId = response.body.singleResult?.keyId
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

    /**
     * Confirm OTP code and Login user
     *
     * @param idToken of parent that get from verifyOptForParent api
     * @param mobileNumber parent mobile number
     *
     */
    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<ParentTokens> {
        // get key id from preferences
        val keyId = storyPreferences.keyId!!
        return when (val response =
            authApiService.verifyOtpForParent(
                VerifyOtpForParentBody(
                    code = code,
                    keyId = keyId,
                    mobileNumber = mobileNumber
                )
            )) {
            is NetworkResponse.Success -> {
                verifyOtpForParentBody = response.body.singleResult
                storyPreferences.apply {
                    parentIdToken = verifyOtpForParentBody?.idToken
                    loggedInMobileNumber = mobileNumber
                    parentRefreshToken = verifyOtpForParentBody?.refreshToken
                }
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


    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit> {
        // get key id from preferences
        val keyId = storyPreferences.keyId!!
        val parentIdToken = storyPreferences.parentIdToken!!
        val phoneNumber = storyPreferences.loggedInMobileNumber ?: ""


        return when (val response =
            authApiService.loginAuthorizedChild(
                ChildLoginBody(
                    mobile = phoneNumber,
                    keyId = keyId,
                    childSSOId = ssoId,
                    deviceId = deviceId,
                    parentIdToken = parentIdToken
                )
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    storyPreferences.apply {
                        updateToken(
                            it?.accessToken,
                            it?.refreshToken
                        )
                    }
                    val userEntity = it?.toDomain(isAuthorized = true, phoneNumber)?.toEntity()
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    userEntity?.let { saveUserInDatabase(it) }
                    Result.Success(Unit)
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

    suspend fun switchAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<String> {

        // get key id from preferences
        val keyId = storyPreferences.keyId!!
        val parentRefreshToken = storyPreferences.parentRefreshToken!!

        // get idToken from  server , if it faced network error , return it to user
        val parentIdToken = when (val idTokenResult = getParentIdToken(parentRefreshToken)) {
            is Result.Success -> {
                idTokenResult.data
            }

            is Result.Error -> {
                return idTokenResult
            }
        }

        val phoneNumber = storyPreferences.loggedInMobileNumber ?: ""


        return when (val response =
            authApiService.loginAuthorizedChild(
                ChildLoginBody(
                    mobile = phoneNumber,
                    keyId = keyId,
                    childSSOId = ssoId,
                    deviceId = deviceId,
                    parentIdToken = parentIdToken
                )
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    storyPreferences.apply {
                        updateToken(
                            it?.accessToken,
                            it?.refreshToken
                        )
                    }
                    val userEntity = it?.toDomain(isAuthorized = true, phoneNumber)?.toEntity()
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    userEntity?.let { saveUserInDatabase(it) }
                    Result.Success("")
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
                    userEntity?.name = metaData.name
                    userEntity?.age = metaData.age ?: 0
                    userEntity?.image = metaData.image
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


    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(): Result<Unit> {

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (storyPreferences.refreshToken!! == BuildConfig.TESTER_REFRESH_TOKEN) {
            afterLogOutWorks()
            return Result.Success(Unit)
        }

        val accessToken = storyPreferences.userToken
        val refreshToken = storyPreferences.refreshToken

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
        storyPreferences.clearAll()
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


    /**
     * refresh token
     */

    private suspend fun getParentIdToken(parentRefreshToken: String): Result<String> {
        return when (val response = authApiService.refreshToken(parentRefreshToken)) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.singleResult!!.idToken)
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

}
package ir.kidzyland.data.source


import android.util.Log
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.ChildLoginBody
import ir.kidzyland.data.models.body.RequestOTPBodyForParent
import ir.kidzyland.data.models.body.VerifyOtpForParentBody
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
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

    private fun saveUserTokens(accessToken: String, refreshToken: String) {
        storyPreferences.userToken = accessToken
        storyPreferences.refreshToken = refreshToken
        Log.d("saveUserTokens", "saveUserTokens: saved successfully")
    }

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> {
        return when (val response = authApiService.refreshToken(refreshToken)) {
            is NetworkResponse.Success -> {
                val tokenResponse = response.body.singleResult
                    ?: return Result.Error(Error.Unknown)

                // Step 2: persist new tokens (access + refresh + time)
                saveUserTokens(
                    accessToken = tokenResponse.accessToken,
                    refreshToken = refreshToken
                )

                // Step 3: fetch & build real UserEntity from profile
                when (val profileResponse = profileApiService.getUserMetaData()) {
                    is NetworkResponse.Success -> {
                        val metaData = profileResponse.body.singleResult
                            ?: return Result.Error(Error.EmptyResult)

                        val userEntity = UserEntity(
                            metaData.ssoId.toLongOrNull() ?: -1,
                            tokenResponse.accessToken,
                            metaData.name,
                            metaData.image,
                            metaData.age,
                            metaData.gender ?: 0,
                            false,
                            metaData.isChild,
                            phoneNumber =  ""
                        )

                        saveUserInDatabase(userEntity)
                        favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                        Result.Success(tokenResponse.accessToken)
                    }

                    is NetworkResponse.ApiError -> {
                        Result.Error(Error.ServerError(profileResponse.body.getErrorMessage()))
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
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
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
    }

    /**
     * Confirm OTP code and Login user
     *
     * @param idToken of parent that get from verifyOptForParent api
     * @param mobileNumber parent mobile number
     *
     */
    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<Unit> {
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
                Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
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


    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit> {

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

package ir.vidzy.data.source

import android.util.Log
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.mappers.toEntity
import ir.vidzy.data.model.body.ChildLoginBodyDto
import ir.vidzy.data.model.body.ConfirmOtpForParentBodyDto
import ir.vidzy.data.model.body.RequestOtpParentBodyDto
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.util.Cacher
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.User
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val vidzyPreferences: VidzyPreferences,
    private val cacher: Cacher,
    private val eventManager: EventManager,
    private val subscriptionRepository: SubscriptionRepository
) {

//    private var confirmOtpForParentResponse: ConfirmOtpForParentResponseDto? = null

    fun getSavedMobileNumber(): String? = vidzyPreferences.userPhoneNumber

    fun getSavedUserName(): String? = vidzyPreferences.loggedInUsername

    suspend fun requestOTPForParent(parentPhoneNumber: String): Result<Unit> {

        if (parentPhoneNumber == RuntimeConfig.testerMobileNumber) {
            loginWithTestNumber()
        }

        return when (val response =
            authApiService.requestOTPForParent(RequestOtpParentBodyDto(mobileNumber = parentPhoneNumber))) {
            is NetworkResponse.Success -> {
                vidzyPreferences.keyId = response.body.singleResult?.keyId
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
                            phoneNumber = ""
                        )

                        // Save profile + update subscription using existing helper
                        when (val profileResult =
                            saveProfileDataAndUpdateSubscription(userEntity)) {
                            is Result.Error -> {
                                profileResult
                            }

                            is Result.Success -> {
                                // Step 4: sync cached data (favorites)
                                favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                                Result.Success(tokenResponse.accessToken)
                            }
                        }
                    }

                    is NetworkResponse.ApiError -> {
                        Result.Error(Error.ServerError(profileResponse.body?.getErrorMessage()))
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

    private suspend fun loginWithTestNumber(): Result<Unit> {
        // get user access token
        when (val response = authApiService.refreshToken(RuntimeConfig.testerRefreshToken)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { tokenResponse ->
                    saveUserTokens(
                        tokenResponse.accessToken,
                        RuntimeConfig.testerRefreshToken
                    )
                    val userEntity = UserEntity(
                        RuntimeConfig.testerUserId.toLong(),
                        tokenResponse.accessToken,
                        RuntimeConfig.testerUsername,
                        null,
                        0,
                        0,
                        false,
                        true,
                        phoneNumber = ""
                    )
                    getProfile(userEntity)
                    return Result.Error(Error.TestUser)
                }
            }

            else -> {}
        }
        return Result.Error(Error.Unknown)
    }

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String
    ): Result<ConfirmOtpForParent> {
        val keyId: String = vidzyPreferences.keyId!!
        return when (val response = authApiService.confirmParentOtpCode(
            ConfirmOtpForParentBodyDto(
                code = otpCode,
                keyId = keyId,
                mobileNumber = phoneNumber
            )
        )) {
            is NetworkResponse.Success -> {
                vidzyPreferences.userPhoneNumber = phoneNumber
                response.body.singleResult?.let {
                    vidzyPreferences.parentRefreshToken = it.refreshToken
                    vidzyPreferences.parentIdToken = it.idToken
                    saveUserInDatabase(it.toEntity(phoneNumber))
                    saveUserTokens(it.accessToken, it.refreshToken)
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.ServerError("کد وارد شده اشتباه است یا دیگر منقضی شده است"))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getAuthorizedChildren(): Result<List<User>> {
        val parentAccessToken =
            getParentTokenData(vidzyPreferences.parentRefreshToken!!)?.accessToken
                ?: return Result.Error(Error.NotLoggedIn)

        return when (val response = authApiService.getAuthorizedChildren(
            accessToken = parentAccessToken
        )) {
            is NetworkResponse.Success -> {
                response.body.result?.let { children ->
                    // return children to choose one of them
                    Result.Success(children.map { item -> item.toDomain(isCached = false) })
                } ?: run {
                    Result.Error(Error.EmptyResult)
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


    private suspend fun loginWithTestNumber(): Result<Unit> {
        // get user access token
        when (val response = authApiService.refreshToken(BuildConfig.TESTER_REFRESH_TOKEN)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { tokenResponse ->
                    saveUserTokens(
                        tokenResponse.accessToken,
                        BuildConfig.TESTER_REFRESH_TOKEN
                    )
                    val userEntity = UserEntity(
                        BuildConfig.TESTER_USER_ID.toLong(),
                        tokenResponse.accessToken,
                        BuildConfig.TESTER_USERNAME,
                        null,
                        0,
                        0,
                        false,
                        true,
                        phoneNumber = ""
                    )
                    getProfile(userEntity)
                    return Result.Error(Error.TestUser)
                }
            }

            else -> {}
        }
        return Result.Error(Error.Unknown)
    }

    /**
     * New Login Flow
     */

    suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> {
        val keyId = vidzyPreferences.keyId!!
        val parentIdToken = vidzyPreferences.parentIdToken!!
        val phoneNumber = vidzyPreferences.userPhoneNumber ?: ""

        return when (val response = authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    vidzyPreferences.userSsoId = childSSOId
                    saveUserTokens(it.accessToken, it.refreshToken)
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    saveProfileDataAndUpdateSubscription(it.toDomain(phoneNumber).toEntity())
                } ?: Result.Error(Error.Unknown)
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


    suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<String> {
        val keyId = vidzyPreferences.keyId!!
        // get idToken from  server , if it faced network error , return it to user
        val parentIdToken = getParentTokenData(vidzyPreferences.parentRefreshToken!!)?.idToken
            ?: return Result.Error(Error.NotLoggedIn)
        val phoneNumber = vidzyPreferences.userPhoneNumber ?: ""

        return when (val response = authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    vidzyPreferences.userSsoId = childSSOId
                    saveUserTokens(it.accessToken, it.refreshToken)
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    saveProfileDataAndUpdateSubscription(it.toDomain(phoneNumber).toEntity())
                    Result.Success("")
                } ?: Result.Error(Error.Unknown)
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
     * Get and Update profile
     */

    private suspend fun getProfile(userEntity: UserEntity): Result<Boolean> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                eventManager.loginAsDependentUser()
                //override user data with meta data values
                response.body.singleResult?.let { metaData ->
                    userEntity.name = metaData.name
                    userEntity.age = metaData.age
                    userEntity.image = metaData.image
                }
                return saveProfileDataAndUpdateSubscription(userEntity)
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    private suspend fun saveProfileDataAndUpdateSubscription(userEntity: UserEntity): Result<Boolean> {
        saveUserInDatabase(userEntity)
        return getSubscriptionStatus()
    }

    /**
     * Check for subscription status, if has active subscription save it , else activate free subscription if exists!
     */

    private suspend fun getSubscriptionStatus(): Result<Boolean> {
        subscriptionRepository.updateSubscriptionStatus()
        return Result.Success(false)
    }

    /**
     * LogOut
     */

    suspend fun revokeToken(): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (vidzyPreferences.refreshToken!! == RuntimeConfig.testerRefreshToken) {
            afterLogOutWorks()
            return Result.Success(Unit)
        }

        return when (val response =
            authApiService.revokeToken(vidzyPreferences.refreshToken!!)) {
            is NetworkResponse.Success -> {
                afterLogOutWorks()
                return Result.Success(Unit)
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

    private suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        vidzyPreferences.clearAll()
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
     * save user accessToken and refreshToken in preferences
     */
    private fun saveUserTokens(accessToken: String, refreshToken: String) {
        vidzyPreferences.userToken = accessToken
        vidzyPreferences.refreshToken = refreshToken
        vidzyPreferences.updateTokenTime()
        Log.d("saveUserTokens", "saveUserTokens: saved successfully")
    }


    /**
     * refresh token
     */

    private suspend fun getParentIdToken(parentRefreshToken: String): Result<RefreshTokenResponseDto> {
        return when (val response = authApiService.refreshToken(parentRefreshToken)) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.singleResult!!)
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

    private suspend fun getParentTokenData(parentRefreshToken: String): RefreshTokenResponseDto? =
        when (val idTokenResult = getParentIdToken(parentRefreshToken)) {
            is Result.Success -> idTokenResult.data
            is Result.Error -> null
        }
}

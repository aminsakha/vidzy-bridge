package ir.vidzy.data.source

import android.util.Log
import ir.kidzy.logger.Logger
import ir.vidzy.data.BuildConfig
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.mappers.toEntity
import ir.vidzy.data.model.body.*
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.DependentUser
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val vidzyPref: VidzyPreferences,
    private val cacher: Cacher,
    private val eventManager: EventManager,
    private val subscriptionRepository: SubscriptionRepository
) {

    companion object {
        const val NEW_LOGIN_FLOW_CODE = 426
        const val NEW_LOGIN_CREATE_CHILD_ERROR = 418
    }

    suspend fun getSavedMobileNumber(): String? = vidzyPref.loggedInMobileNumber

    suspend fun getSavedUserName(): String? = vidzyPref.loggedInUsername

    suspend fun isUserExists(mobileNumber: String, childName: String): Boolean {
        return when (val response = authApiService.userExists(mobileNumber, childName)) {
            is NetworkResponse.Success -> response.body.singleResult!!
            else -> false
        }
    }

    suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>> {
        // Check for tester mobile number
        if (mobileNumber == BuildConfig.TESTER_MOBILE_NUMBER) {
            // get user access token
            when (val response = authApiService.refreshToken(BuildConfig.TESTER_REFRESH_TOKEN)) {
                is NetworkResponse.Success -> {
                    response.body.singleResult?.let { tokenResponse ->
                        saveUserAccessToken(
                            tokenResponse.accessToken,
                            BuildConfig.TESTER_REFRESH_TOKEN
                        )
                        val userEntity = UserEntity(
                            BuildConfig.TESTER_USER_ID.toLong(),
                            tokenResponse.accessToken,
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

                else -> {}
            }
            Result.Error(Error.Unknown)
        }


        return when (val response = authApiService.getDependentUsers(mobileNumber = mobileNumber)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { dependentUsers ->
                    return Result.Success(dependentUsers.map { item -> item.toDomain() })
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                if (response.code == NEW_LOGIN_FLOW_CODE) {
                    Result.Error(Error.UpgradeNeed)
                } else {
                    Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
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

    suspend fun getDependentUsersMetaData(
        ssoId: Long,
        username: String,
        active: Boolean
    ): Result<DependentUser> {
        return when (val response = authApiService.getUserInfoBySSOId(ssoId = ssoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { metaData ->
                    return Result.Success(
                        DependentUser(
                            ssoId = ssoId,
                            username = username,
                            active = active,
                            avatar = metaData.avatar,
                            nickname = metaData.nickname,
                            privateInfo = metaData.privateInfo,
                            userId = metaData.userId
                        )
                    )
                }
                Result.Error(Error.Unknown)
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

    suspend fun getParentChildren(parentAccessToken: String): Result<List<DependentUser>> {
        return when (val response = authApiService.getParentChildren(parentAccessToken)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { dependentUsers ->
                    return Result.Success(dependentUsers.map { item -> item.toDomain() })
                }
                Result.Error(Error.Unknown)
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
     * Request to send a code to user's mobile number
     *
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun requestOTPForChild(mobileNumber: String, childName: String): Result<Unit> {
        return when (val response = authApiService.requestOTP(
            RequestOTPBody(
                mobileNumber = mobileNumber,
                userName = childName,
                keyId = vidzyPref.keyId
            )
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    vidzyPref.keyId = it.keyId
                    return Result.Success(Unit)
                }
                Result.Error(Error.Unknown)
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

    suspend fun requestOTPForParent(parentPhoneNumber: String): Result<Unit> {

        if (parentPhoneNumber == BuildConfig.TESTER_MOBILE_NUMBER) {
            // get user access token
            when (val response = authApiService.refreshToken(BuildConfig.TESTER_REFRESH_TOKEN)) {
                is NetworkResponse.Success -> {
                    response.body.singleResult?.let { tokenResponse ->
                        saveUserAccessToken(
                            tokenResponse.accessToken,
                            BuildConfig.TESTER_REFRESH_TOKEN
                        )
                        val userEntity = UserEntity(
                            BuildConfig.TESTER_USER_ID.toLong(),
                            tokenResponse.accessToken,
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

                else -> {}
            }
            Result.Error(Error.Unknown)
        }

        return when (val response =
            authApiService.requestOTPForParent(RequestOTPParenBody(mobileNumber = parentPhoneNumber))) {
            is NetworkResponse.Success -> {
                vidzyPref.keyId = response.body.singleResult?.keyId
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

    /**
     * Confirm OTP code and Login user
     *
     * @param code OTP code that sent to user mobile number
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun confirmChildOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        isNewUser: Boolean,
        deviceID: String?
    ): Result<Boolean> {
        // get key id from preferences
        val keyId = vidzyPref.keyId!!
        return when (val response =
            authApiService.confirmOTP(ConfirmOTPBody(code, keyId, mobileNumber, deviceID))) {
            is NetworkResponse.Success -> {
                vidzyPref.loggedInMobileNumber = mobileNumber
                //save user in database
                response.body.singleResult?.let {
                    saveUserAccessToken(it.accessToken, it.refreshToken)
                    val userEntity = it.toDomain().toEntity()
                    return if (!isNewUser) {
                        favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                        getProfile(userEntity)
                    } else {
                        updateProfile(userEntity, name, age, avatar)
                    }
                }
                Result.Error(Error.Unknown)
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

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String
    ): Result<ConfirmOtpForParent> {
        val keyId: String = vidzyPref.keyId!!
        return when (val response = authApiService.confirmParentOtpCode(
            ConformOtpForParentBody(
                code = otpCode,
                keyId = keyId,
                mobileNumber = phoneNumber
            )
        )) {
            is NetworkResponse.Success -> {
                vidzyPref.loggedInMobileNumber = phoneNumber
                vidzyPref.userPhoneNumber = phoneNumber
                response.body.singleResult?.let {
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

    /**
     * New Login Flow
     */

    suspend fun childLogin(
        mobile: String,
        parentIdToken: String,
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> {
        val keyId = vidzyPref.keyId!!
        return when (val response = authApiService.childLogin(
            ChildLoginBody(
                mobile = mobile,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    vidzyPref.userSsoId = childSSOId
                    saveUserAccessToken(it!!.accessToken, it.refreshToken)
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    getProfile(it.toDomain().toEntity())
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


    suspend fun createChild(
        mobile: String,
        deviceId: String?,
        parentAccessToken: String,
        parentIdToken: String,
        nickname: String,
        avatar: String,
        age: Int,
        gender: Int
    ): Result<Boolean> {
        return when (val response =
            authApiService.createChild(
                parentAccessToken,
                CreateChildBody(
                    mobile,
                    parentIdToken,
                    vidzyPref.keyId!!,
                    deviceId,
                    nickname,
                    avatar,
                    age,
                    gender
                )
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult.let {
                    vidzyPref.userSsoId = it?.ssoId?.toLong()
                    saveUserAccessToken(it!!.accessToken, it.refreshToken)
                    val userEntity = it.toDomain().toEntity()
                    saveProfileDataAndActivateFreeSubscription(userEntity)
                }
            }

            is NetworkResponse.ApiError -> {
                if (response.code == NEW_LOGIN_CREATE_CHILD_ERROR) {
                    Result.Error(Error.CreateChild)
                } else {
                    Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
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
     * Get and Update profile
     */

    private suspend fun updateProfile(
        userEntity: UserEntity,
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Boolean> {
        return when (val response = profileApiService.updateUserMetaData(
            UpdateMetaDataBody(
                newAge,
                newName,
                newAvatar
            )
        )) {
            is NetworkResponse.Success -> {
                eventManager.signupAsDependentUser()
                //override user data with meta data values
                userEntity.nickName = newName
                userEntity.age = newAge
                userEntity.avatar = newAvatar
                saveUserInDatabase(userEntity)
                return getSubscriptionStatus()
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    private suspend fun getProfile(userEntity: UserEntity): Result<Boolean> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                eventManager.loginAsDependentUser()
                //override user data with meta data values
                response.body.singleResult?.let { metaData ->
                    userEntity.nickName = metaData.nickname
                    userEntity.age = metaData.age
                    userEntity.avatar = metaData.avatar
                }
                return saveProfileDataAndActivateFreeSubscription(userEntity)
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    private suspend fun saveProfileDataAndActivateFreeSubscription(userEntity: UserEntity): Result<Boolean> {
        saveUserInDatabase(userEntity)
        return getSubscriptionStatus()
    }

    /**
     * Check for subscription status, if has active subscription save it , else activate free subscription if exists!
     */

    private suspend fun getSubscriptionStatus(): Result<Boolean> {
        subscriptionRepository.updateSubscriptionStatus()
        Logger.d(" Subscription state :  ${subscriptionRepository.hasSubscription()}")
        return Result.Success(false)
    }

    /**
     * LogOut
     */

    suspend fun revokeToken(): Result<Unit> {
        if (!vidzyPref.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (vidzyPref.refreshToken!! == BuildConfig.TESTER_REFRESH_TOKEN) {
            afterLogOutWorks()
            return Result.Success(Unit)
        }

        return when (val response =
            authApiService.revokeToken(vidzyPref.refreshToken!!)) {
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
        vidzyPref.clearAll()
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
    private fun saveUserAccessToken(accessToken: String, refreshToken: String) {
        vidzyPref.userToken = accessToken
        vidzyPref.refreshToken = refreshToken
        vidzyPref.updateTokenTime()
    }
}
package ir.vidzy.data.source

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.extension.getOrNull
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.mappers.toEntity
import ir.vidzy.data.model.body.ChildLoginBodyDto
import ir.vidzy.data.model.body.ConfirmOtpForParentBodyDto
import ir.vidzy.data.model.body.RequestOtpParentBodyDto
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val vidzyPreferences: VidzyPreferences,
    private val cacher: Cacher,
    private val eventManager: EventManager,
    private val subscriptionRepository: SubscriptionRepository
) : BaseDataSource() {

    fun getSavedMobileNumber(): String? = vidzyPreferences.userPhoneNumber

    fun getSavedUserName(): String? = vidzyPreferences.loggedInUsername

    suspend fun requestOTPForParent(parentPhoneNumber: String): Result<Int> {

        if (parentPhoneNumber == RuntimeConfig.testerMobileNumber) {
            loginWithTestNumber()
        }

        return authApiService.requestOTPForParent(RequestOtpParentBodyDto(mobileNumber = parentPhoneNumber))
            .mapEntityOrError(
                getOne = {
                    vidzyPreferences.keyId = it.singleResult?.keyId
                    it.singleResult?.expires_in ?: 120
                },
                mapOne = { it }
            )
    }

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String
    ): Result<Unit> {
        val keyId: String = vidzyPreferences.keyId!!

        return authApiService.confirmParentOtpCode(
            ConfirmOtpForParentBodyDto(
                code = otpCode,
                keyId = keyId,
                mobileNumber = phoneNumber
            )
        ).mapEntityOrError(
            getOne = {
                vidzyPreferences.userPhoneNumber = phoneNumber
                it.singleResult?.let { data ->
                    vidzyPreferences.parentRefreshToken = data.refreshToken
                    vidzyPreferences.parentIdToken = data.idToken
                    saveUserInDatabase(data.toEntity(phoneNumber))
                    saveUserTokens(data.accessToken, data.refreshToken)
                }
            },
            mapOne = {}
        )
    }


    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> {

        return authApiService.refreshToken(refreshToken)
            .mapEntityOrError(
                getOne = {
                    it.singleResult?.let { tokenResponse ->
                        saveUserTokens(
                            accessToken = tokenResponse.accessToken,
                            refreshToken = refreshToken
                        )
                        getUserMetaData(tokenResponse).getOrNull()
                    }
                },
                mapOne = { it },
                nullError = Error.Unknown
            )
    }

    private suspend fun getUserMetaData(tokenResponse: RefreshTokenResponseDto): Result<String> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = {
                    val metaData = it.singleResult

                    val userEntity = UserEntity(
                        metaData?.ssoId?.toLongOrNull() ?: -1,
                        tokenResponse.accessToken,
                        metaData?.name,
                        metaData?.image,
                        metaData?.age ?: 0,
                        metaData?.gender ?: 0,
                        false,
                        metaData?.isChild,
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
                    }.getOrNull()
                },
                mapOne = { it }
            )
    }

    private suspend fun loginWithTestNumber(): Result<Unit> {
        return authApiService.refreshToken(RuntimeConfig.testerRefreshToken)
            .mapEntityOrError(
                getOne = {
                    it.singleResult?.let { tokenResponse ->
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
                        Result.Error(Error.TestUser)
                    }
                },
                mapOne = {},
                nullError = Error.TestUser
            )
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

        return authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        ).mapEntityOrError(
            getOne = {
                it.singleResult?.let { data ->
                    vidzyPreferences.userSsoId = childSSOId
                    saveUserTokens(data.accessToken, data.refreshToken)
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    saveProfileDataAndUpdateSubscription(
                        data.toDomain(phoneNumber).toEntity()
                    ).getOrNull()
                }
            },
            mapOne = { it },
            nullError = Error.Unknown
        )
    }

    suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<String> {
        val keyId = vidzyPreferences.keyId!!
        // get idToken from  server , if it faced network error , return it to user
        val parentIdToken = getParentTokenData()?.idToken
            ?: return Result.Error(Error.NotLoggedIn)
        val phoneNumber = vidzyPreferences.userPhoneNumber ?: ""

        return authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        ).mapEntityOrError(
            getOne = {
                it.singleResult?.let { data ->
                    vidzyPreferences.userSsoId = childSSOId
                    saveUserTokens(data.accessToken, data.refreshToken)
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    saveProfileDataAndUpdateSubscription(data.toDomain(phoneNumber).toEntity())
                }
            },
            mapOne = { "" },
            nullError = Error.Unknown
        )
    }


    /**
     * Get and Update profile
     */

    private suspend fun getProfile(userEntity: UserEntity): Result<Boolean> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = {
                    eventManager.loginAsDependentUser()
                    it.singleResult?.let { metaData ->
                        userEntity.name = metaData.name
                        userEntity.age = metaData.age
                        userEntity.image = metaData.image
                    }
                    saveProfileDataAndUpdateSubscription(userEntity).getOrNull()
                },
                mapOne = { it }
            )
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

    suspend fun revokeToken(): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            // DO NOT REVOKE TESTER REFRESH TOKEN
            if (vidzyPreferences.refreshToken!! == RuntimeConfig.testerRefreshToken) {
                afterLogOutWorks()
                Result.Success(Unit)
            }

            authApiService
                .revokeToken(vidzyPreferences.refreshToken!!)
                .mapSuccessOrError {
                    afterLogOutWorks()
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
    }
}

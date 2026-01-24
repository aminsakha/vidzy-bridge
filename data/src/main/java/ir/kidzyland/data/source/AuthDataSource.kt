package ir.kidzyland.data.source


import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.ChildLoginBody
import ir.kidzyland.data.models.body.RequestOTPBodyForParent
import ir.kidzyland.data.models.body.VerifyOtpForParentBody
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.ChildLoginResponse
import ir.kidzyland.data.models.response.RefreshTokenResponse
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.data.util.onResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
) : BaseDataSource {

    fun getSavedMobileNumber(): String? = storyPreferences.loggedInMobileNumber

    /**
     * Request to send a code to user's mobile number
     *
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun requestOTPForParent(mobileNumber: String): Result<Int> {
        return authApiService.requestOTPForParent(RequestOTPBodyForParent(mobileNumber = mobileNumber))
            .onResponse { otpResponse ->
                storyPreferences.keyId = otpResponse?.singleResult?.keyId
            }.mapEntityOrError(
                getOne = { otpResponse -> otpResponse.singleResult?.expires_in ?: 120 },
                mapOne = { seconds -> seconds },
                nullError = Error.Unknown,
            )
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
        return storyPreferences.keyId?.let { keyId ->
            val verifyOtpForParentRequestBody = VerifyOtpForParentBody(
                code = code,
                keyId = keyId,
                mobileNumber = mobileNumber,
            )
            authApiService.verifyOtpForParent(verifyOtpForParentBody = verifyOtpForParentRequestBody)
                .onResponse { response ->
                    val data = response?.singleResult
                    data?.let {
                        saveMobileAndVerifiedData(data, mobileNumber)
                    }
                }
                .mapSuccessOrError()

        } ?: Result.Error(Error.Unknown)
    }

    private suspend fun saveMobileAndVerifiedData(
        data: VerifyOtpForParentResponse,
        mobileNumber: String
    ) {
        storyPreferences.apply {
            parentIdToken = data.idToken
            loggedInMobileNumber = mobileNumber
            parentRefreshToken = data.refreshToken
            updateToken(data.accessToken, data.refreshToken)
        }
        saveUserInDatabase(data.toEntity(mobileNumber))
    }

    suspend fun getAuthorizedChildren(): Result<List<User>> {
        val parentAccessToken = storyPreferences.parentRefreshToken?.let {
            getParentTokenData(parentRefreshToken = it)
        }?.accessToken ?: return Result.Error(Error.NotLoggedIn)

        return authApiService.getAuthorizedChildren(
            accessToken = parentAccessToken
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain(false) },
            emptyError = Error.EmptyResult,
        )
    }

    /**
     * refresh token
     */

    fun getToken() = storyPreferences.userToken

    suspend fun refreshToken(): Result<String> {
        val refreshToken = storyPreferences.refreshToken
        return if (refreshToken.isNullOrEmpty()) {
            return Result.Error(Error.Unknown)
        } else {
            requireLogin {
                authApiService.refreshToken(refreshToken)
                    .onResponse { response ->
                        response?.singleResult?.let {
                            storyPreferences.updateToken(
                                userToken = it.accessToken,
                                refreshToken = it.refreshToken
                            )
                        }
                    }
                    .mapEntityOrError(
                        getOne = { response -> response.singleResult },
                        mapOne = { it.accessToken },
                        nullError = Error.EmptyResult,
                    )
            }
        }
    }

    // FIXME: couldn't handle by current mappers. Result of second api call should be returned.
    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> {
        return when (val response = authApiService.refreshToken(refreshToken)) {
            is NetworkResponse.Success -> {
                val tokenResponse = response.body.singleResult
                    ?: return Result.Error(Error.Unknown)

                // Step 2: persist new tokens (access + refresh + time)
                storyPreferences.updateToken(
                    tokenResponse.accessToken,
                    refreshToken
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

    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit> {
        val keyId = storyPreferences.keyId
        val parentIdToken =
            storyPreferences.parentRefreshToken?.let { getParentTokenData(parentRefreshToken = it)?.idToken }
        return if (keyId == null || parentIdToken == null) {
            Result.Error(Error.NotLoggedIn)
        } else {
            val phoneNumber = storyPreferences.loggedInMobileNumber ?: ""
            return authApiService.loginAuthorizedChild(
                ChildLoginBody(
                    mobile = phoneNumber,
                    keyId = keyId,
                    childSSOId = ssoId,
                    deviceId = deviceId,
                    parentIdToken = parentIdToken
                )
            ).onResponse { response ->
                response?.singleResult?.let {
                    saveChildLoginConfig(response = it, phoneNumber)
                }
            }.mapSuccessOrError()
        }
    }

    private suspend fun saveChildLoginConfig(
        response: ChildLoginResponse,
        phoneNumber: String
    ) {
        storyPreferences.updateToken(
            userToken = response.accessToken,
            refreshToken = response.refreshToken,
        )
        val userEntity = response.toDomain(isAuthorized = true, phoneNumber).toEntity()
        favouriteDataSource.getFavouritesFromServerAndSaveInDb()
        saveUserInDatabase(userEntity)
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

    private suspend fun getParentIdToken(parentRefreshToken: String): Result<RefreshTokenResponse> {
        return authApiService.refreshToken(parentRefreshToken)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
            )
    }

    private suspend fun getParentTokenData(parentRefreshToken: String): RefreshTokenResponse? =
        when (val idTokenResult = getParentIdToken(parentRefreshToken)) {
            is Result.Success -> idTokenResult.data
            is Result.Error -> null
        }

}
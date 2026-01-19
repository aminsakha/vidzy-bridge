package ir.kidzyland.data.source


import ir.kidzyland.data.BuildConfig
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
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.data.util.onResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    // FIXME: Move Local dependencies to Repository
    private val userDAO: UserDAO,
    private val eventManager: EventManager
) : BaseDataSource {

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
            authApiService.getAuthorizedChildren(accessToken = it)
                .onResponse { response ->
                    val children = response?.result
                    if (children?.isEmpty() == true) {
                        storyPreferences.loggedInMobileNumber = mobileNumber
                        //execute only in login process
                        if (isLoginProcess) {
                            verifyOtpForParentBody?.let { verifyOtpForParentResponse ->
                                saveUserInDatabase(verifyOtpForParentResponse.toEntity(mobileNumber))
                                storyPreferences.updateToken(
                                    verifyOtpForParentResponse.accessToken,
                                    verifyOtpForParentResponse.refreshToken
                                )
                            }
                        }
                    }
                }
                .mapEntitiesOrError(
                    getList = { response ->
                        response.result
                    },
                    mapItem = { item ->
                        item.toDomain(false)
                    },
                    emptyError = Error.EmptyResult,
                )
        } ?: Result.Error(Error.NotLoggedIn)
    }

    private suspend fun loginWithTestNumber(mobileNumber: String?) {
        authApiService.refreshToken(BuildConfig.TESTER_REFRESH_TOKEN)
            .onResponse { tokenResponse ->
                storyPreferences.updateToken(
                    tokenResponse?.singleResult?.accessToken,
                    BuildConfig.TESTER_REFRESH_TOKEN,
                )
                val userEntity = UserEntity(
                    id = BuildConfig.TESTER_USER_ID.toLong(),
                    username = BuildConfig.TESTER_SSO_ID,
                    name = tokenResponse?.singleResult?.accessToken,
                    image = BuildConfig.TESTER_USERNAME,
                    age = 0,
                    gender = 0,
                    isAuthorized = false,
                    isChild = false,
                    phoneNumber = mobileNumber
                )
                getUserMetaDataAndUpdateUser(userEntity)
            }
            .mapSuccessOrError()

    }

    /**
     * refresh token
     */

    fun getToken() = storyPreferences.userToken

    suspend fun refreshToken(): Result<String> {
        val refreshToken = storyPreferences.refreshToken
        return if (refreshToken.isNullOrEmpty()) {
            Result.Error(Error.Unknown)
        } else {
            authApiService.refreshToken(refreshToken = refreshToken)
                .onResponse { response ->
                    storyPreferences.updateToken(
                        userToken = response?.singleResult?.accessToken,
                        refreshToken = response?.singleResult?.refreshToken
                    )
                    response?.singleResult?.accessToken
                }
                .mapEntityOrError(
                    getOne = {
                        it.singleResult
                    },
                    mapOne = { accessToken ->
                        accessToken.accessToken
                    },
                    nullError = Error.EmptyResult,
                )
        }

    }

    /**
     * Request to send a code to user's mobile number
     *
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun requestOTPForParent(mobileNumber: String): Result<Int> {
        return authApiService.requestOTPForParent(
            RequestOTPBodyForParent(
                mobileNumber = mobileNumber
            )
        )
            .onResponse { otpResponse ->
                storyPreferences.keyId = otpResponse?.singleResult?.keyId
            }
            .mapEntityOrError(
                getOne = { otpResponse ->
                    otpResponse.singleResult?.expires_in ?: 120
                },
                mapOne = { seconds ->
                    seconds
                },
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
        return storyPreferences.keyId?.let { keyId ->
            val verifyOtpForParentBodyRequest = VerifyOtpForParentBody(
                code = code,
                keyId = keyId,
                mobileNumber = mobileNumber
            )
            authApiService.verifyOtpForParent(verifyOtpForParentBodyRequest)
                .onResponse(
                    onSuccess = { response ->
                        verifyOtpForParentBody = response?.singleResult
                        storyPreferences.apply {
                            parentIdToken = verifyOtpForParentBody?.idToken
                            loggedInMobileNumber = mobileNumber
                            parentRefreshToken = verifyOtpForParentBody?.refreshToken
                        }
                    }
                ).mapSuccessOrError()
        } ?: Result.Error(Error.Unknown)
    }


    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit> {

        // get key id from preferences
        val keyId = storyPreferences.keyId
        val parentRefreshToken = storyPreferences.parentRefreshToken
        if (keyId == null || parentRefreshToken == null) {
            return Result.Error(Error.Unknown)
        } else {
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

            return authApiService.loginAuthorizedChild(
                ChildLoginBody(
                    mobile = phoneNumber,
                    keyId = keyId,
                    childSSOId = ssoId,
                    deviceId = deviceId,
                    parentIdToken = parentIdToken
                )
            ).onResponse { response ->
                response?.singleResult.let { userEntity ->
                    storyPreferences.updateToken(
                        userToken = userEntity?.accessToken,
                        refreshToken = userEntity?.refreshToken,
                    )
                    val userEntity =
                        userEntity?.toDomain(isAuthorized = true, phoneNumber)?.toEntity()
                    favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                    userEntity?.let { saveUserInDatabase(userEntity) }
                }
            }.mapSuccessOrError()
        }
    }


    private suspend fun getUserMetaDataAndUpdateUser(userEntity: UserEntity?): Result<Unit> {

        return profileApiService.getUserMetaData()
            .onResponse(
                onSuccess = { response ->
                    eventManager.loginAsDependentUser()
                    response?.singleResult?.let { metaData ->
                        userEntity?.name = metaData.name
                        userEntity?.age = metaData.age
                        userEntity?.image = metaData.image
                    }
                    userEntity?.let {
                        saveUserInDatabase(userEntity)
                    }

                },
                onError = {
                    eventManager.userLoginError()
                },
            )
            .mapSuccessOrError()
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
        return authApiService.refreshToken(parentRefreshToken).mapEntityOrError(
            getOne = { response ->
                response.singleResult?.idToken
            },
            mapOne = { idToken ->
                idToken
            }
        )
    }

}
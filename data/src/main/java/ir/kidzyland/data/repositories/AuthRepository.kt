package ir.kidzyland.data.repositories


import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.ProfileMetaData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.FavouriteRemoteDataSource
import ir.kidzyland.data.source.local.AuthLocalDataSource
import ir.kidzyland.data.source.remote.AuthRemoteDataSource
import ir.kidzyland.data.source.remote.ProfileRemoteDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.onResult
import ir.kidzyland.domain.models.ChildLogin
import ir.kidzyland.domain.models.OTPResponse
import ir.kidzyland.domain.models.RefreshToken
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.VerifyOtpForParent
import ir.kidzyland.domain.models.toUser
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    val authRemoteDataSource: AuthRemoteDataSource,
    val authLocalDataSource: AuthLocalDataSource,
    val favouriteRemoteDataSource: FavouriteRemoteDataSource,
    val profileRemoteDataSource: ProfileRemoteDataSource,
) : BaseRepository, IAuthRepository {

    override fun getToken(): String? = authLocalDataSource.getToken()

    override suspend fun refreshToken(): String? = authLocalDataSource.getRefreshToken()

    override suspend fun getSavedMobileNumber(): String? =
        authLocalDataSource.getSavedMobileNumber()

    override suspend fun requestOTPForParent(mobileNumber: String): Result<OTPResponse> {
        return authRemoteDataSource.requestOTPForParent(mobileNumber).onResult {
            authLocalDataSource.saveKeyId(it?.keyId)
        }
    }

    override suspend fun verifyOtpForParent(
        code: String, mobileNumber: String
    ): Result<VerifyOtpForParent> {
        return authLocalDataSource.getKeyId()?.let { keyId ->
            return authRemoteDataSource.verifyOtpForParent(
                code = code, mobileNumber = mobileNumber, keyId = keyId
            ).onResult { data ->
                data?.let {
                    authLocalDataSource.saveMobileAndVerifiedData(data, mobileNumber)
                }
            }
        } ?: Result.Error(Error.Unknown)
    }

    override suspend fun getAuthorizedChildren(): Result<List<User>> {
        val refreshTokenResponse = authLocalDataSource.getParentRefreshToken()?.let {
            authRemoteDataSource.refreshExpiredToken(refreshToken = it)
        }
        return if (refreshTokenResponse is Result.Success) {
            authRemoteDataSource.getAuthorizedChildren(
                parentAccessToken = refreshTokenResponse.data.accessToken,
            )
        } else {
            return Result.Error(Error.NotLoggedIn)
        }
    }

    override suspend fun refreshUserToken(): Result<RefreshToken> {
        val refreshToken = authLocalDataSource.getRefreshToken()
        return if (refreshToken.isNullOrEmpty()) {
            Result.Error(Error.Unknown)
        } else {
            requireLogin {
                authRemoteDataSource.refreshExpiredToken(refreshToken).onResult { refreshToken ->
                    authLocalDataSource.updateToken(
                        accessToken = refreshToken?.accessToken,
                        refreshToken = refreshToken?.refreshToken,
                    )
                }
            }
        }
    }

    override suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> {
        val accessToken =
            (authRemoteDataSource.refreshExpiredToken(refreshToken) as? Result.Success)?.data?.accessToken
        return accessToken?.let {
            // Step 2: persist new tokens (access + refresh + time)
            authLocalDataSource.updateToken(accessToken = accessToken, refreshToken = refreshToken)
            // Step 3: fetch & build real UserEntity from profile
            val userMetaDataResult = profileRemoteDataSource.getUserMetaData()
            return if (userMetaDataResult is Result.Success) {
                saveUser(
                    accessToken = accessToken,
                    profileMetaData = userMetaDataResult.data,
                )
                favouriteRemoteDataSource.getFavouritesFromServerAndSaveInDb()
                Result.Success(accessToken)
            } else {
                Result.Error(Error.Unknown)
            }
        } ?: Result.Error(Error.Unknown)
    }


    override suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<ChildLogin> {
        val keyId = authLocalDataSource.getKeyId()
        val parentIdToken = getParentIdToken()

        return if (keyId == null || parentIdToken == null) {
            Result.Error(Error.NotLoggedIn)
        } else {
            val phoneNumber = authLocalDataSource.getLoggedInPhoneNumber()
            loginAuthorizedChild(phoneNumber, keyId, ssoId, deviceId, parentIdToken).onResult {
                favouriteRemoteDataSource.getFavouritesFromServerAndSaveInDb()
            }
        }
    }

    private suspend fun loginAuthorizedChild(
        phoneNumber: String,
        keyId: String,
        ssoId: Long,
        deviceId: String,
        parentIdToken: String,
    ): Result<ChildLogin> = authRemoteDataSource.loginAuthorizedChild(
        phoneNumber = phoneNumber,
        keyId = keyId,
        ssoId = ssoId,
        deviceId = deviceId,
        parentIdToken = parentIdToken,
    ).onResult { data ->
        data?.let {
            saveChildLoginConfig(
                phoneNumber = phoneNumber,
                childLogin = data,
            )
        }
    }


    private suspend fun saveChildLoginConfig(
        childLogin: ChildLogin, phoneNumber: String
    ) {
        authLocalDataSource.updateToken(
            accessToken = childLogin.accessToken,
            refreshToken = childLogin.refreshToken,
        )
        val userEntity = childLogin.toUser(isAuthorized = true, phoneNumber).toEntity()
        authLocalDataSource.saveUser(userEntity)
    }

    private suspend fun getParentIdToken(): String? {
        val result = authLocalDataSource.getParentRefreshToken()?.let { parentRefreshToken ->
            authRemoteDataSource.refreshExpiredToken(refreshToken = parentRefreshToken)
        }
        return (result as? Result.Success)?.data?.idToken
    }

    private suspend fun saveUser(
        accessToken: String,
        profileMetaData: ProfileMetaData,
    ) {
        val userEntity = UserEntity(
            id = profileMetaData.ssoId.toLongOrNull() ?: -1,
            username = accessToken,
            name = profileMetaData.name,
            image = profileMetaData.image,
            age = profileMetaData.age,
            gender = profileMetaData.gender ?: 0,
            isAuthorized = false,
            isChild = profileMetaData.isChild,
            phoneNumber = ""
        )
        authLocalDataSource.saveUser(userEntity)
    }
}
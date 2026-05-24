package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.AuthLocalDataSource
import ir.vidzy.data.datasource.remote.AuthRemoteDataSource
import ir.vidzy.data.extension.getOrNull
import ir.vidzy.data.extension.mapResultOrError
import ir.vidzy.data.extension.mapSuccessResultOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.toEntity
import ir.vidzy.data.model.response.RefreshTokenDto
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.data.model.response.toEntity
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepository
@Inject
constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val authLocalDataSource: AuthLocalDataSource,
) : IAuthRepository {

    override fun getToken(): String? = authLocalDataSource.getToken()

    override fun setAccessToken(token: String) {
        authLocalDataSource.setAccessToken(token)
    }

    override fun getRefreshToken(): String? = authLocalDataSource.getRefreshToken()

    override fun setRefreshToken(refreshToken: String) {
        authLocalDataSource.setRefreshToken(refreshToken)
    }

    override fun getSavedRefreshTokens(): List<ir.vidzy.domain.model.SavedToken> =
        authLocalDataSource.getSavedRefreshTokens()

    override fun addSavedRefreshToken(token: String, name: String?) {
        authLocalDataSource.addSavedRefreshToken(token, name)
    }

    override fun removeSavedRefreshToken(token: String) {
        authLocalDataSource.removeSavedRefreshToken(token)
    }

    override suspend fun getSavesMobileNumber(): String? =
        authLocalDataSource.getSavedMobileNumber()

    override suspend fun getSavesUserName(): String? = authLocalDataSource.getSavedUserName()

    override suspend fun revokeToken(): Result<Unit> =
        requireLogin(authLocalDataSource::userNotLoggedIn) {
            authRemoteDataSource
                .revokeToken(authLocalDataSource.getRefreshToken())
                .mapSuccessResultOrError { authLocalDataSource.afterLogOutWorks() }
        }

    override suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> =
        authRemoteDataSource.loginWithTestRefreshToken(refreshToken).mapResultOrError { data ->
            authLocalDataSource.saveUserTokens(
                accessToken = data.accessToken,
                refreshToken = refreshToken,
            )
            getUserMetaData(data).getOrNull() ?: ""
        }

    override suspend fun requestOtpForParent(parentPhoneNumber: String): Result<Int> {
        return authRemoteDataSource.requestOTPForParent(parentPhoneNumber).mapResultOrError { data
            ->
            authLocalDataSource.saveKeyId(data.keyId)
            data.expires_in
        }
    }

    override suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String): Result<Unit> =
        authRemoteDataSource
            .confirmParentOtpCode(
                otpCode = otpCode,
                phoneNumber = phoneNumber,
                keyId = authLocalDataSource.getKeyId() ?: "",
            )
            .mapSuccessResultOrError { data ->
                authLocalDataSource.apply {
                    saveUserPhoneNumber(phoneNumber)
                    saveParentToken(data.refreshToken, data.idToken)
                    saveUserInDatabase(data.toEntity(phoneNumber))
                    saveUserTokens(data.accessToken, data.refreshToken)
                }
            }

    override suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?,
    ): Result<Boolean> {
        val phoneNumber = authLocalDataSource.getSavedMobileNumber() ?: ""
        return authRemoteDataSource
            .loginAuthorizedChild(
                childSSOId = childSSOId,
                deviceId = deviceId,
                keyId = authLocalDataSource.getKeyId() ?: "",
                parentIdToken = authLocalDataSource.getParentIdToken() ?: "",
                phoneNumber = phoneNumber,
            )
            .mapResultOrError { data ->
                authLocalDataSource.apply {
                    saveSsoId(childSSOId)
                    saveUserTokens(data.accessToken, data.refreshToken)
                }
                authLocalDataSource
                    .saveProfileDataAndUpdateSubscription(data.toDomain(phoneNumber).toEntity())
                    .getOrNull() ?: false
            }
    }

    override suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?,
    ): Result<String> {
        val phoneNumber = authLocalDataSource.getSavedMobileNumber() ?: ""
        return authRemoteDataSource
            .switchAuthorizedChild(
                childSSOId = childSSOId,
                deviceId = deviceId,
                keyId = authLocalDataSource.getKeyId() ?: "",
                phoneNumber = phoneNumber,
            )
            .mapResultOrError { data ->
                authLocalDataSource.apply {
                    saveSsoId(childSSOId)
                    saveUserTokens(data.accessToken, data.refreshToken)
                    saveProfileDataAndUpdateSubscription(data.toDomain(phoneNumber).toEntity())
                }
                ""
            }
    }

    private suspend fun getUserMetaData(tokenResponse: RefreshTokenDto): Result<String> =
        authRemoteDataSource.getUserMetaData().mapResultOrError { metaData ->
            val userEntity =
                UserEntity(
                    metaData.ssoId.toLongOrNull() ?: -1,
                    tokenResponse.accessToken,
                    metaData.name,
                    metaData.image,
                    metaData.age,
                    metaData.gender ?: 0,
                    false,
                    metaData.isChild,
                    phoneNumber = "",
                )
            // Save profile + update subscription using existing helper
            authLocalDataSource.saveProfileDataAndUpdateSubscription(userEntity)
            tokenResponse.accessToken
        }

    private suspend fun getProfile(userEntity: UserEntity): Result<Boolean> =
        authRemoteDataSource.getProfile().mapResultOrError { metaData ->
            userEntity.name = metaData.name
            userEntity.age = metaData.age
            userEntity.image = metaData.image
            authLocalDataSource.saveProfileDataAndUpdateSubscription(userEntity).getOrNull()
                ?: false
        }
}

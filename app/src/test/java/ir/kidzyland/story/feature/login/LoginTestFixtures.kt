package ir.kidzyland.story.feature.login

import ir.kidzyland.core.ui.events.AnalyticsEventModel
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.RemoteConfig
import ir.kidzyland.domain.models.auth.*
import ir.kidzyland.domain.models.profile.*
import ir.kidzyland.domain.repositories.*
import ir.kidzyland.story.feature.login.device.LoginDeviceTokenProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class FakeAuthRepository : IAuthRepository {
    var savedMobileNumber: String? = null
    var requestOtpCalls = 0
    var verifyOtpCalls = 0
    var childLoginCalls = 0
    var requestedChildSsoId: Long? = null
    var requestedDeviceId: String? = null
    var requestOtpBlock: suspend (String) -> Result<OTP> = { Result.Success(OTP("key", 120)) }
    var verifyOtpBlock: suspend (String, String) -> Result<VerifyOtpForParent> =
        { _, _ -> Result.Success(parentVerification()) }
    var authorizedChildrenResult: Result<List<User>> = Result.Success(emptyList())
    var childLoginBlock: suspend (Long, String) -> Result<ChildLogin> =
        { _, _ -> Result.Success(childLogin()) }

    override fun isLoggedIn() = false

    override fun getToken(): String? = null

    override fun setAccessToken(token: String) = Unit

    override fun getRefreshToken(): String? = null

    override fun setRefreshToken(refreshToken: String) = Unit

    override suspend fun getSavedMobileNumber() = savedMobileNumber

    override suspend fun requestOTPForParent(mobileNumber: String): Result<OTP> {
        requestOtpCalls++
        return requestOtpBlock(mobileNumber)
    }

    override suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String,
    ): Result<VerifyOtpForParent> {
        verifyOtpCalls++
        return verifyOtpBlock(code, mobileNumber)
    }

    override suspend fun getAuthorizedChildren() = authorizedChildrenResult

    override suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String> =
        Result.Success(refreshToken)

    override suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<ChildLogin> {
        childLoginCalls++
        requestedChildSsoId = ssoId
        requestedDeviceId = deviceId
        return childLoginBlock(ssoId, deviceId)
    }

    override fun getSavedRefreshTokens(): List<SavedToken> = emptyList()

    override fun addSavedRefreshToken(token: String, name: String?) = Unit

    override fun removeSavedRefreshToken(token: String) = Unit
}

internal class FakeBaseInfoRepository(
    var remoteConfigResult: Result<RemoteConfig> = Result.Success(remoteConfig())
) : IBaseInfoRepository {
    override suspend fun getAboutUsContent(): Result<String> = Result.Success("")

    override suspend fun getPrivacyPolicyContent(): Result<String> = Result.Success("")

    override suspend fun getBanners(): Result<List<Banner>> = Result.Success(emptyList())

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ): Result<Unit> = Result.Success(Unit)

    override suspend fun getRemoteConfig(currentVersionCode: Int) = remoteConfigResult

    override fun getUserChangedSliderTimerCount() = 0
}

internal class FakeProfileRepository(var user: User? = null) : IProfileRepository {
    override fun getProfile(): Flow<User?> = flowOf(user)

    override suspend fun updateUserProfile(): Result<Unit> = Result.Success(Unit)

    override suspend fun logout(): Result<Unit> = Result.Success(Unit)

    override fun isMusicMute() = false

    override fun setMusicMute(mute: Boolean) = Unit

    override fun setNightMode(mode: String) = Unit

    override fun getNightMode() = ""
}

internal class RecordingEventUseCase : ISendEventUseCase {
    val events = mutableListOf<AnalyticsEventModel>()

    override fun invoke(event: AnalyticsEventModel, sendFirebase: Boolean, sendAdTrace: Boolean) {
        events += event
    }
}

internal class FakeLoginDeviceTokenProvider(private val token: String? = "device-token") :
    LoginDeviceTokenProvider {
    override suspend fun getToken(): String? = token
}

internal fun user(
    ssoId: Long,
    name: String? = "Child $ssoId",
    username: String = "child_$ssoId",
) = User(
    ssoId = ssoId,
    username = username,
    name = name,
    avatar = null,
    age = 8,
    gender = null,
    userType = UserType.CHILD,
    isAuthorized = true,
    phoneNumber = null,
    isCached = false,
)

private fun remoteConfig() =
    RemoteConfig(
        isUpdateReady = false,
        isForceUpdate = false,
        title = "",
        description = "",
        link = "",
        newFeatures = mutableListOf(),
        podBoxLink = "",
        userChangedSliderTimerCount = null,
        loginEnable = true,
    )

private fun parentVerification() =
    VerifyOtpForParent(
        accessToken = "access",
        refreshToken = "refresh",
        expiresIn = 120,
        firstname = "Parent",
        idToken = "id",
        lastname = "",
        picture = "",
        ssoId = "1",
        userId = 1,
        username = "parent",
    )

private fun childLogin() =
    ChildLogin(
        accessToken = "access",
        refreshToken = "refresh",
        expiresIn = 120,
        age = 8,
        gender = 0,
        image = "",
        name = "Child",
        ssoId = "2",
        userId = "2",
        username = "child",
    )

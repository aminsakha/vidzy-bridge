package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.RemoteConfig

interface IBaseInfoRepository {

    suspend fun getAboutUsContent(): Result<String>

    suspend fun getPrivacyPolicyContent(): Result<String>

    suspend fun getBanners(): Result<List<Banner>>

    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ): Result<Unit>

    suspend fun getRemoteConfig(currentVersionCode: Int): Result<RemoteConfig>

    fun getUserChangedSliderTimerCount(): Int
}

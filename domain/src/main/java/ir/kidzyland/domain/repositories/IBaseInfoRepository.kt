package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.RemoteConfig

interface IBaseInfoRepository {

    suspend fun getAboutUsContent(): Result<String>

    suspend fun getPrivacyPolicyContent(): Result<String>

    suspend fun getBanners(type: BannerType?): Result<List<Banner>>

    suspend fun reportClientMessage(
        type: String,
        metadata: Map<String, Any?>,
    ): Result<Unit>

    suspend fun getRemoteConfig(currentVersionCode: Int): Result<RemoteConfig>

    fun isLoginEnabled(): Boolean

    fun getUserChangedSliderTimerCount(): Int
}

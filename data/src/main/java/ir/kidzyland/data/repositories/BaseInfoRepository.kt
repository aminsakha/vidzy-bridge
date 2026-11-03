package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.BaseInfoRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.RemoteConfig
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class BaseInfoRepository
@Inject
constructor(
    private val storyPreferences: StoryPreferences,
    private val baseInfoRemoteDataSource: BaseInfoRemoteDataSource,
) : IBaseInfoRepository {

    private var cachedRemoteConfig: RemoteConfig? = null

    override suspend fun getAboutUsContent(): Result<String> {
        return baseInfoRemoteDataSource.getAboutUsContent()
    }

    override suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseInfoRemoteDataSource.getPrivacyPolicyContent()
    }

    override suspend fun getBanners(): Result<List<Banner>> {
        return baseInfoRemoteDataSource.getAllBanners()
    }

    override suspend fun reportClientMessage(
        type: String,
        metadata: Map<String, Any?>,
    ): Result<Unit> {
        return baseInfoRemoteDataSource.reportClientMessage(
            type = type,
            metadata = metadata,
        )
    }

    override suspend fun getRemoteConfig(currentVersionCode: Int): Result<RemoteConfig> {
        cachedRemoteConfig?.let {
            return Result.Success(it)
        }
        val result = baseInfoRemoteDataSource.getRemoteConfig(currentVersionCode)
        if (result is Result.Success) {
            val info = result.data
            cachedRemoteConfig = info
        }
        return result
    }

    override fun isLoginEnabled(): Boolean = cachedRemoteConfig?.loginEnable ?: true

    override fun getUserChangedSliderTimerCount(): Int =
        cachedRemoteConfig?.userChangedSliderTimerCount ?: 0
}

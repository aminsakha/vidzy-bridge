package ir.kidzyland.data.repositories

import ir.kidzyland.data.models.response.RemoteConfigDTO
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.source.remote.BaseInfoRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.RemoteConfig
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class BaseInfoRepository
@Inject
constructor(
    private val baseInfoRemoteDataSource: BaseInfoRemoteDataSource,
) : IBaseInfoRepository {

    private val remoteConfigMutex = Mutex()
    private var cachedRemoteConfig: RemoteConfigDTO? = null
    private val bannersMutex = Mutex()
    private var cachedBanners: List<Banner>? = null

    override suspend fun getAboutUsContent(): Result<String> {
        return baseInfoRemoteDataSource.getAboutUsContent()
    }

    override suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseInfoRemoteDataSource.getPrivacyPolicyContent()
    }

    override suspend fun getBanners(type: BannerType?): Result<List<Banner>> {
        val banners = bannersMutex.withLock {
            cachedBanners ?: when (val result = baseInfoRemoteDataSource.getAllBanners()) {
                is Result.Success -> result.data.also { cachedBanners = it }
                is Result.Error -> return result
            }
        }
        return Result.Success(if (type == null) banners else banners.filter { it.type == type })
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

    override suspend fun getRemoteConfig(currentVersionCode: Int?): Result<RemoteConfig> =
        remoteConfigMutex.withLock {
            val config = cachedRemoteConfig ?: when (val result = baseInfoRemoteDataSource.getRemoteConfig()) {
                is Result.Success -> result.data.also { cachedRemoteConfig = it }
                is Result.Error -> return@withLock result
            }
            Result.Success(config.toDomain(currentVersionCode))
        }

    override fun getUserChangedSliderTimerCount(): Int =
        cachedRemoteConfig?.sharedSetting?.userChangedSliderTimerCount ?: 0
}

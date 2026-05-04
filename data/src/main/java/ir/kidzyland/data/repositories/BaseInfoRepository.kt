package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.BaseInfoRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.RemoteConfig
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class BaseInfoRepository @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val baseInfoRemoteDataSource: BaseInfoRemoteDataSource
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

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return baseInfoRemoteDataSource.reportCrash(
            title = title,
            stacktrace = stacktrace,
            appVersion = appVersion,
            androidVersion = androidVersion,
            deviceModel = deviceModel,
            deviceBrand = deviceBrand
        )
    }
    
    override suspend fun getRemoteConfig(currentVersionCode: Int): Result<RemoteConfig> {
        cachedRemoteConfig?.let {
            return Result.Success(it)
        }
        val result = baseInfoRemoteDataSource.getRemoteConfig(currentVersionCode)
        if (result is Result.Success) {
            val info = result.data
            updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
            cachedRemoteConfig = info
        }
        return result
    }

    private fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        timerCount?.let {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }
}

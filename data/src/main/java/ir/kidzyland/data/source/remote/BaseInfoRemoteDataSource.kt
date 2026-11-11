package ir.kidzyland.data.source.remote

import android.os.Build
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.models.body.ClientMessageBody
import ir.kidzyland.data.models.response.BannerDTO
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.util.mapEntitiesAllowEmpty
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.RemoteConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BaseInfoRemoteDataSource @Inject constructor(private val baseApiService: BaseApiService) {

    /** get about us content */
    suspend fun getAboutUsContent(): Result<String> {
        return baseApiService
            .getAboutContent()
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it.content },
                emptyError = Error.Empty,
            )
    }

    /** get privacy policy content */
    suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseApiService
            .getPrivacyContent()
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it.content },
                emptyError = Error.EmptyResult,
            )
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        val response = baseApiService.getAllBanners()
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.ServerError(response.body.message))
        }
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return when (val result = response.mapEntitiesAllowEmpty(
            getList = { it.result },
            mapItem = { banner: BannerDTO? -> banner?.toDomain(imageBaseUrl) },
        )) {
            is Result.Success -> Result.Success(result.data.filterNotNull())
            is Result.Error -> result
        }
    }

    suspend fun getRemoteConfig(currentVersionCode: Int): Result<RemoteConfig> {
        return baseApiService
            .getRemoteConfig()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { item -> item.toDomain(currentVersionCode) },
                nullError = Error.Unknown,
            )
    }

    suspend fun reportClientMessage(
        type: String,
        metadata: Map<String, Any?>,
    ): Result<Unit> {
        val clientMessageBody =
            ClientMessageBody(
                type = type,
                client = "android",
                appVersion = BuildConfig.VERSION_NAME,
                osVersion = Build.VERSION.RELEASE,
                androidVersion = Build.VERSION.SDK_INT,
                deviceModel = Build.MODEL,
                deviceBrand = Build.BRAND,
                metadata = metadata,
            )
        return baseApiService.reportClientMessage(clientMessageBody).mapSuccessOrError()
    }
}

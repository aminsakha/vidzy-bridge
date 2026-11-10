package ir.kidzyland.data.source.remote

import android.os.Build
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.models.body.ClientMessageBody
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.util.mapEntitiesOrError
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
        return baseApiService
            .getAllBanners()
            .mapEntitiesOrError(getList = { it.result }, mapItem = { it.toDomain() })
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

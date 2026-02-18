package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class BannerRemoteDataSource @Inject constructor(
    private val generalApiService: GeneralApiService
) {
    suspend fun getBanners(): Result<List<BannerItemDto>> =
        generalApiService.getBanners()
            .mapEntitiesOrError(
                getList = { response ->
                    response.result ?: response.singleResult?.let { listOf(it) }
                },
                mapItem = { it }
            )
}

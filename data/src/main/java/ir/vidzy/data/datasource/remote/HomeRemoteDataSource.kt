package ir.vidzy.data.datasource.remote

import ir.vidzy.core.data.safeApiCall
import ir.vidzy.core.domain.DataError
import ir.vidzy.core.domain.Result
import ir.vidzy.core.domain.map
import ir.vidzy.data.api.HomeApiService
import ir.vidzy.data.mapper.home.toDomain
import ir.vidzy.data.model.response.home.HomeSectionDto
import ir.vidzy.domain.model.home.HomeSection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRemoteDataSource
@Inject
constructor(private val homeApiService: HomeApiService) {
    suspend fun getHomeSections(): Result<List<HomeSection>, DataError.Network> =
        safeApiCall {
            homeApiService.getHomeSections()
        }.map { result ->
            result.orEmpty().map(HomeSectionDto::toDomain)
        }
}

package ir.vidzy.data.repository

import ir.vidzy.core.domain.DataError
import ir.vidzy.core.domain.Result
import ir.vidzy.data.datasource.remote.HomeRemoteDataSource
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.repository.IHomeRepository
import javax.inject.Inject

class HomeRepository
@Inject
constructor(private val homeRemoteDataSource: HomeRemoteDataSource) : IHomeRepository {
    override suspend fun getHomeSections(): Result<List<HomeSection>, DataError.Network> =
        homeRemoteDataSource.getHomeSections()
}

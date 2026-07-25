package ir.vidzy.domain.repository

import ir.vidzy.core.domain.DataError
import ir.vidzy.core.domain.Result
import ir.vidzy.domain.model.home.HomeSection

interface IHomeRepository {
    suspend fun getHomeSections(): Result<List<HomeSection>, DataError.Network>
}

package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.remote.BaseInfoRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class BaseInfoRepository @Inject constructor(
    private val baseInfoRemoteDataSource: BaseInfoRemoteDataSource
) : IBaseInfoRepository {


    override suspend fun getAboutUsContent(): Result<String> {
        return baseInfoRemoteDataSource.getAboutUsContent()
    }


    override suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseInfoRemoteDataSource.getPrivacyPolicyContent()
    }

}

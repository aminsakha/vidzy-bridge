package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.BaseInfoDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class BaseInfoRepository @Inject constructor(private val baseInfoDataSource: BaseInfoDataSource) :
    IBaseInfoRepository {


    override suspend fun getAboutUsContent(): Result<String> {
        return baseInfoDataSource.getAboutUsContent()
    }


    override suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseInfoDataSource.getPrivacyPolicyContent()
    }

    override suspend fun getLoginReasonContent(): Result<String> {
        return baseInfoDataSource.getLoginReasonContent()
    }

}
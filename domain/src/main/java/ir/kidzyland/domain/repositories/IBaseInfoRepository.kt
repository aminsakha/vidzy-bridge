package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result

interface IBaseInfoRepository {

    suspend fun getAboutUsContent(): Result<String>

    suspend fun getPrivacyPolicyContent(): Result<String>

    suspend fun getLoginReasonContent(): Result<String>

}
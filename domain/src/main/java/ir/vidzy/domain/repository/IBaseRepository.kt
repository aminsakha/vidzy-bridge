package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

interface IBaseRepository {

    suspend fun getAboutUsText(): Result<String>

    suspend fun getPrivacyText(): Result<String>

}
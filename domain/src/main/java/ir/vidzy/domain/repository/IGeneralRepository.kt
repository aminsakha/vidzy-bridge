package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner

interface IGeneralRepository {

    suspend fun getAboutUsText(): Result<String>

    suspend fun getPrivacyText(): Result<String>

    suspend fun checkForPromotion(): Result<Banner>

    fun seeThePromotion(id: String)

    fun setMusicState(isMute: Boolean)

    fun readMusicState(): Boolean

}
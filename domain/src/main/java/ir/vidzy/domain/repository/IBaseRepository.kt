package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Promotion

interface IBaseRepository {

    suspend fun getAboutUsText(): Result<String>

    suspend fun getPrivacyText(): Result<String>

    suspend fun checkForPromotion(): Result<Promotion>

    fun seeThePromotion(id: String)

    fun setMusicState(isMute: Boolean)

    fun readMusicState(): Boolean

}
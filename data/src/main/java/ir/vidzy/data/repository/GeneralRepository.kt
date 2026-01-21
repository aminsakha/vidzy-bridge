package ir.vidzy.data.repository

import ir.vidzy.data.source.GeneralDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class GeneralRepository @Inject constructor(private val baseDataSource: GeneralDataSource) :
    IGeneralRepository {

    override suspend fun getAboutUsText(): Result<String> {
        return baseDataSource.getAboutUsText()
    }

    override suspend fun getPrivacyText(): Result<String> {
        return baseDataSource.getPrivacyText()
    }

    override suspend fun checkForPromotion(): Result<Banner> {
        return baseDataSource.getPromotion()
    }

    override fun seeThePromotion(id: String) {
        baseDataSource.seenPromotion(id)
    }

    override fun setMusicState(isMute: Boolean) {
        baseDataSource.setMusicState(isMute)
    }

    override fun readMusicState(): Boolean {
        return baseDataSource.readMusicState()
    }
}
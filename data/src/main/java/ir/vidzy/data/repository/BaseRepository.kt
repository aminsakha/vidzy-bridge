package ir.vidzy.data.repository

import ir.vidzy.data.source.BaseDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Promotion
import ir.vidzy.domain.repository.IBaseRepository
import javax.inject.Inject

class BaseRepository @Inject constructor(private val baseDataSource: BaseDataSource) :
    IBaseRepository {

    override suspend fun getAboutUsText(): Result<String> {
        return baseDataSource.getAboutUsText()
    }

    override suspend fun getPrivacyText(): Result<String> {
        return baseDataSource.getPrivacyText()
    }

    override suspend fun checkForPromotion(): Result<Promotion> {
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
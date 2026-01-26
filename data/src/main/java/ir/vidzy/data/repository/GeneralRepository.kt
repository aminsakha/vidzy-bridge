package ir.vidzy.data.repository

import ir.vidzy.data.source.GeneralDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.repository.IGeneralRepository
import java.util.Date
import javax.inject.Inject

class GeneralRepository @Inject constructor(private val generalDataSource: GeneralDataSource) :
    IGeneralRepository {

    override suspend fun getAboutUsText(): Result<String> {
        return generalDataSource.getAboutUsText()
    }

    override suspend fun getPrivacyText(): Result<String> {
        return generalDataSource.getPrivacyText()
    }

    override suspend fun checkForPromotion(): Result<Banner> {
        return generalDataSource.getPromotion()
    }

    override fun seeThePromotion(id: String) {
        generalDataSource.seenPromotion(id)
    }

    override fun setMusicState(isMute: Boolean) {
        generalDataSource.setMusicState(isMute)
    }

    override fun readMusicState(): Boolean {
        return generalDataSource.readMusicState()
    }

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return generalDataSource.reportCrash(
            title,
            stacktrace,
            appVersion,
            androidVersion,
            deviceModel,
            deviceBrand
        )
    }

    override suspend fun isUsingIranianIp(): Result<Boolean> {
        return generalDataSource.isUsingIranianIp()
    }

    override fun getSupportNumber(): String = generalDataSource.getSupportNumber()

    /** rate */
    override fun setRememberMeDate(newDate: Date) {
        generalDataSource.setRememberMeDate(newDate)
    }

    override fun setDontShowDate(newDate: Date) {
        generalDataSource.setDontShowDate(newDate)
    }

    override suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> {
        return generalDataSource.isUserAllowedToRate(marketType)
    }

    /** update */
    override suspend fun checkForUpdate(
        currentVersionCode: Int,
        flavor: String
    ): Result<UpdateInfo> {
        return generalDataSource.checkForUpdate(currentVersionCode, flavor)
    }

    override fun resetCheckUpdateFlag() {
        generalDataSource.resetUpdateCheckFlag()
    }

    override fun setAppParameters(versionName: String, versionCode: Int) {
        generalDataSource.setAppParameters(versionName, versionCode)
    }
}
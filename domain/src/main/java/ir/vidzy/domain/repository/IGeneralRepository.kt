package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.RemoteConfigInfo
import java.util.Date

interface IGeneralRepository {

    suspend fun refreshBannersAtStartup(): Result<Unit>

    suspend fun getAboutUsText(): Result<String>

    suspend fun getPrivacyText(): Result<String>

    suspend fun checkForPromotion(): Result<Banner>

    fun seeThePromotion(id: String)

    fun setMusicState(isMute: Boolean)

    fun readMusicState(): Boolean

    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ): Result<Unit>

    suspend fun isUsingIranianIp(): Result<Boolean>

    fun getSupportNumber(): String

    /** rate * */
    fun setRememberMeDate(newDate: Date)

    fun setDontShowDate(newDate: Date)

    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean>

    /** remote config (includes update config) */
    suspend fun getRemoteConfig(currentVersionCode: Int, flavor: String): Result<RemoteConfigInfo>

    fun resetCheckUpdateFlag()

    fun setAppParameters(versionName: String, versionCode: Int)
}

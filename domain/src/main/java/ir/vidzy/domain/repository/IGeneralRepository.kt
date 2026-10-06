package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import java.util.Date

interface IGeneralRepository {

    suspend fun refreshBannersAtStartup(): Result<Unit>

    suspend fun getAboutUsText(): Result<String>

    suspend fun getPrivacyText(): Result<String>

    suspend fun checkForPromotion(): Result<Banner>

    fun setMusicState(isMute: Boolean)

    fun readMusicState(): Boolean

    suspend fun reportClientMessage(
        type: ClientMessageType,
        metadata: Map<String, Any?>,
    ): Result<Unit>

    suspend fun isUsingIranianIp(): Result<Boolean>

    /** rate * */
    fun setRememberMeDate(newDate: Date)

    fun setDontShowDate(newDate: Date)

    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean>

    /** remote config (includes update config) */
    suspend fun getRemoteConfig(currentVersionCode: Int, flavor: String): Result<RemoteConfigInfo>
}

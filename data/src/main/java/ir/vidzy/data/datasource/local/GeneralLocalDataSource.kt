package ir.vidzy.data.datasource.local

import ir.kidzy.logger.Logger
import ir.vidzy.data.db.dao.BannerDAO
import ir.vidzy.data.model.entity.BannerCategory
import ir.vidzy.data.model.entity.toChallengeBanner
import ir.vidzy.data.model.entity.toFilmBanner
import ir.vidzy.data.model.entity.toHomeBannerProduct
import ir.vidzy.data.model.entity.toPromotionBanner
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.data.model.response.toEntity
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.ChallengeBanner
import ir.vidzy.domain.model.HomeProduct
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneralLocalDataSource
@Inject
constructor(private val bannerDAO: BannerDAO, private val vidzyPreferences: VidzyPreferences) {

    // 20 days interval
    private val DONT_SHOW_INTERVAL: Long = 259200000

    // 3 days interval
    private val REMEMBER_ME_INTERVAL: Long = 1728000000

    fun userNotLoggedIn(): Boolean = vidzyPreferences.userNotLoggedIn()

    fun getSupportNumber(): String = vidzyPreferences.supportNumber ?: ""

    fun getAllowedEpisodeNumber(): String = vidzyPreferences.allowedEpisodeNumber ?: ""

    fun getForceLogoutId(): Long = vidzyPreferences.forceLogoutId

    fun seenPromotion(id: String) {
        vidzyPreferences.lastSeenPromotion = id
    }

    fun setMusicState(isMute: Boolean) {
        vidzyPreferences.backgroundMusicState = isMute
    }

    fun readMusicState(): Boolean {
        return vidzyPreferences.backgroundMusicState
    }

    fun setRememberMeDate(newDate: Date) {
        vidzyPreferences.rememberMeDateRate = newDate.time
    }

    fun setDontShowDate(newDate: Date) {
        vidzyPreferences.dontShowDateRate = newDate.time
    }

    fun setAppParameters(versionName: String, versionCode: Int) {
        //        vidzyPreferences.versionName = versionName
        //        vidzyPreferences.appVersion = versionCode
    }

    fun setAppInfo(
        supportNumber: String,
        allowedWatchTimeFilm: String,
        allowedEpisodeNumber: String,
    ) {
        vidzyPreferences.supportNumber = supportNumber
        vidzyPreferences.allowedWatchTimeFilm = allowedWatchTimeFilm
        vidzyPreferences.allowedEpisodeNumber = allowedEpisodeNumber
    }

    fun setForceLogoutId(id: Long) {
        vidzyPreferences.forceLogoutId = id
    }

    fun dontShowConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "dontShowConditionPassed : ${vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL}" +
                "System.currentTimeMillis() : ${System.currentTimeMillis()}",
        )
        return vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL > System.currentTimeMillis()
    }

    fun rememberMeConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "rememberMeConditionPassed : ${vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL}" +
                "System.currentTimeMillis() : ${System.currentTimeMillis()}",
        )
        return vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL >
            System.currentTimeMillis()
    }

    suspend fun replaceAll(items: List<BannerItemDto>) {
        bannerDAO.replaceAll(items.map { it.toEntity() })
    }

    suspend fun getPromotion(): Result<Banner> {
        val banner =
            bannerDAO.getByType(BannerCategory.PROMOTION).firstNotNullOfOrNull {
                it.toPromotionBanner()
            } ?: return Result.Error(Error.NotFound)
        return Result.Success(banner)
    }

    suspend fun getChallengeBanner(): Result<ChallengeBanner> {
        val challengeBanner =
            bannerDAO.getByType(BannerCategory.CHALLENGE).firstNotNullOfOrNull {
                it.toChallengeBanner()
            } ?: return Result.Error(Error.NotFound)
        return Result.Success(challengeBanner)
    }

    suspend fun getFilmBanners(): Result<List<Banner>> {
        val banners = bannerDAO.getByType(BannerCategory.FILM).mapNotNull { it.toFilmBanner() }
        if (banners.isEmpty()) return Result.Error(Error.NotFound)
        return Result.Success(banners)
    }

    suspend fun getHomeBanners(): List<HomeProduct> {
        return bannerDAO.getByType(BannerCategory.HOMEPAGE).mapNotNull { it.toHomeBannerProduct() }
    }

    fun setDefaultVideoQuality(quality: String) {
        vidzyPreferences.defaultVideoQuality = quality
    }

    fun isUserLoggedIn() = vidzyPreferences.isUserLoggedIn()
}

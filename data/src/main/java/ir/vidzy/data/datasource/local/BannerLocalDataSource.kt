package ir.vidzy.data.datasource.local

import ir.vidzy.data.db.dao.BannerDAO
import ir.vidzy.data.model.entity.*
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.data.model.response.toEntity
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.HomeProduct
import javax.inject.Inject

class BannerLocalDataSource @Inject constructor(
    private val bannerDAO: BannerDAO
) {

    suspend fun replaceAll(items: List<BannerItemDto>) {
        bannerDAO.replaceAll(items.map { it.toEntity() })
    }

    suspend fun getPromotion(): Result<Banner> {
        val banner = bannerDAO.getByType(BannerCategory.PROMOTION)
            .firstNotNullOfOrNull { it.toPromotionBanner() }
            ?: return Result.Error(Error.NotFound)
        return Result.Success(banner)
    }

    suspend fun getChallengeBannerImage(): Result<String> {
        val imageHash = bannerDAO.getByType(BannerCategory.CHALLENGE)
            .firstNotNullOfOrNull { it.toImageHash() }
            ?: return Result.Error(Error.NotFound)
        return Result.Success(imageHash)
    }

    suspend fun getFilmBanners(): Result<List<Banner>> {
        val banners = bannerDAO.getByType(BannerCategory.FILM)
            .mapNotNull { it.toFilmBanner() }
        if (banners.isEmpty()) return Result.Error(Error.NotFound)
        return Result.Success(banners)
    }

    suspend fun getHomeBanners(): List<HomeProduct> {
        return bannerDAO.getByType(BannerCategory.HOMEPAGE)
            .mapNotNull { it.toHomeBannerProduct() }
    }
}

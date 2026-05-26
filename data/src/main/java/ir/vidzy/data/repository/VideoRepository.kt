package ir.vidzy.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.vidzy.data.datasource.local.GeneralLocalDataSource
import ir.vidzy.data.datasource.paging.GetAllFilmPagingDataSource
import ir.vidzy.data.datasource.paging.GetRelatedVideosPagingDataSource
import ir.vidzy.data.datasource.paging.GetVideoListByTagPagingDataSource
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class VideoRepository
@Inject
constructor(
    private val videoRemoteDataSource: VideoRemoteDataSource,
    private val generalLocalDataSource: GeneralLocalDataSource,
    private val preferences: VidzyPreferences,
) : IVideoRepository {

    override suspend fun getVideo(videoId: Long): Result<Video> =
        videoRemoteDataSource.getVideo(videoId)

    override suspend fun getNextVideo(videoId: Long): Result<Video> =
        videoRemoteDataSource.getNextVideo(videoId)

    override suspend fun createPlayEvent(entityId: Long, postId: Long) {
        videoRemoteDataSource.createPlayedEvent(entityId, postId)
    }

    override suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> =
        videoRemoteDataSource.getRelatedVideos(videoId, page)

    override fun getRelatedVideosPaging(videoId: Long, pageSize: Int): Flow<PagingData<Video>> =
        Pager(
                config =
                    PagingConfig(
                        pageSize = pageSize,
                        initialLoadSize = pageSize,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = {
                    GetRelatedVideosPagingDataSource(videoRemoteDataSource, videoId)
                },
            )
            .flow

    override suspend fun getHomeData(page: Int): Result<List<HomeSection>> {
        return when (val response = videoRemoteDataSource.getHomePageData(page)) {
            is Result.Success -> {
                val homepageBanners = generalLocalDataSource.getHomeBanners()
                val mappedSections =
                    response.data.map { section ->
                        if (section.type != HomeProductType.Banners) return@map section
                        section.copy(items = homepageBanners)
                    }
                Result.Success(mappedSections)
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun downloadRequest(entityId: Long, marketType: String): Result<Boolean> =
        requireLogin(preferences::userNotLoggedIn) {
            videoRemoteDataSource.downloadRequest(entityId, marketType)
        }

    override suspend fun publishDownloadEvent(entityId: Long) {
        videoRemoteDataSource.publishDownloadEvent(entityId)
    }

    override suspend fun getFilmsBanners(): Result<List<Banner>> =
        generalLocalDataSource.getFilmBanners()

    override suspend fun getAllFilms(
        filmName: String,
        page: Int,
        pageSize: Int,
    ): Result<List<Video>> = videoRemoteDataSource.getAllFilms(filmName, page, pageSize)

    override fun getAllFilmsPaging(pageSize: Int): Flow<PagingData<Video>> =
        Pager(
                config =
                    PagingConfig(
                        pageSize = pageSize,
                        initialLoadSize = pageSize,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = { GetAllFilmPagingDataSource(videoRemoteDataSource) },
            )
            .flow

    override fun getAllowedWatchTimeFilm(): String? = preferences.allowedWatchTimeFilm

    override suspend fun registerVideoForStream(videoId: Long, flavor: String): Result<Stream> =
        requireLogin(preferences::userNotLoggedIn) {
            videoRemoteDataSource.registerVideoForStream(
                videoId = videoId,
                flavor = flavor,
                defaultQuality = preferences.defaultVideoQuality,
                userToken = preferences.userToken,
            )
        }

    override suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean> =
        requireLogin(preferences::userNotLoggedIn) {
            videoRemoteDataSource.userCanWatch(entityId, flavor)
        }

    override suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String,
    ): Result<Boolean> = videoRemoteDataSource.saveWatchTime(entityId, watchTime, marketType)

    override suspend fun getUserActivityInfo(entityId: Long): Result<ProductInfo> =
        videoRemoteDataSource.getUserActivityInfo(entityId)

    override suspend fun likeProductToggleAction(postId: Long, isLiked: Boolean): Result<Unit> =
        requireLogin(preferences::userNotLoggedIn) {
            videoRemoteDataSource.likeProductToggleAction(postId, isLiked)
        }

    override suspend fun dislikeProductToggleAction(
        postId: Long,
        isDisliked: Boolean,
    ): Result<Unit> =
        requireLogin(preferences::userNotLoggedIn) {
            videoRemoteDataSource.dislikeProductToggleAction(postId, isDisliked)
        }

    override suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int,
    ): Result<List<Video>> = videoRemoteDataSource.getVideoListByTag(tags, page, pageSize)

    override fun getVideoListByTagPaging(
        tags: List<String>,
        pageSize: Int,
    ): Flow<PagingData<Video>> =
        Pager(
                config =
                    PagingConfig(
                        pageSize = pageSize,
                        initialLoadSize = pageSize,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = {
                    GetVideoListByTagPagingDataSource(videoRemoteDataSource, tags)
                },
            )
            .flow
}
